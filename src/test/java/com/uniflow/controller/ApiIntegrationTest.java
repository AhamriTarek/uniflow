package com.uniflow.controller;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired EntityManager em;

    private long creerEtudiant(String nom, String email) throws Exception {
        String corps = "{\"nom\":\"" + nom + "\",\"prenom\":\"Test\",\"email\":\"" + email
                + "\",\"dateNaissance\":\"2000-01-01\"}";
        String rep = mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(rep).get("id").asLong();
    }

    private long creerFormation(String titre, int capacite) throws Exception {
        String corps = "{\"titre\":\"" + titre + "\",\"description\":\"d\",\"dureeHeures\":20,\"capaciteMax\":" + capacite + "}";
        String rep = mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode n = json.readTree(rep);
        return n.get("id").asLong();
    }

    private void inscrire(long e, long f, int statutHttp) throws Exception {
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":" + e + ",\"formationId\":" + f + "}")).andExpect(status().is(statutHttp));
    }

    @Test
    void crudEtudiant() throws Exception {
        long id = creerEtudiant("Alpha", "alpha@x.fr");
        mvc.perform(get("/api/etudiants/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Alpha"));
        mvc.perform(put("/api/etudiants/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Beta\",\"prenom\":\"T\",\"email\":\"alpha@x.fr\",\"dateNaissance\":\"1999-05-05\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Beta"));
        mvc.perform(get("/api/etudiants")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/etudiants?nom=bet")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/etudiants?nom=zzz")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(delete("/api/etudiants/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/etudiants/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void validationRenvoie400EnFrancais() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"\",\"prenom\":\"x\",\"email\":\"pas-un-email\",\"dateNaissance\":\"2999-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erreur").value("Bad Request"))
                .andExpect(jsonPath("$.chemin").value("/api/etudiants"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message", containsString("Le nom est obligatoire")))
                .andExpect(jsonPath("$.message", containsString("L'email n'est pas valide")))
                .andExpect(jsonPath("$.message", containsString("dans le passé")));
    }

    @Test
    void jsonIllisibleEtParametreInvalide400() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON).content("{pas du json"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/etudiants/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void formationValeursNonPositives400() throws Exception {
        mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titre\":\"X\",\"dureeHeures\":0,\"capaciteMax\":-3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("strictement positive")));
    }

    @Test
    void introuvable404() throws Exception {
        mvc.perform(get("/api/formations/9999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.message", containsString("9999")));
        mvc.perform(delete("/api/etudiants/9999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/inscriptions/9999")).andExpect(status().isNotFound());
    }

    @Test
    void emailEtTitreEnDoublon409() throws Exception {
        creerEtudiant("Un", "dup@x.fr");
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"Deux\",\"prenom\":\"x\",\"email\":\"dup@x.fr\",\"dateNaissance\":\"2000-01-01\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        creerFormation("Titre unique", 3);
        mvc.perform(post("/api/formations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titre\":\"Titre unique\",\"dureeHeures\":5,\"capaciteMax\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void formationPleine409EtDoublonInscription409() throws Exception {
        long f = creerFormation("Petite formation", 2);
        long e1 = creerEtudiant("E1", "e1@x.fr");
        long e2 = creerEtudiant("E2", "e2@x.fr");
        long e3 = creerEtudiant("E3", "e3@x.fr");
        inscrire(e1, f, 201);
        inscrire(e1, f, 409);
        inscrire(e2, f, 201);
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":" + e3 + ",\"formationId\":" + f + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("pleine")));
    }

    @Test
    void annulerUneInscriptionLibereUnePlace() throws Exception {
        long f = creerFormation("Formation une place", 1);
        long e1 = creerEtudiant("A1", "a1@x.fr");
        long e2 = creerEtudiant("A2", "a2@x.fr");
        String rep = mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":" + e1 + ",\"formationId\":" + f + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andReturn().getResponse().getContentAsString();
        long ins = json.readTree(rep).get("id").asLong();
        inscrire(e2, f, 409);
        mvc.perform(put("/api/inscriptions/" + ins).contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":" + e1 + ",\"formationId\":" + f + ",\"statut\":\"ANNULEE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("ANNULEE"));
        inscrire(e2, f, 201);
        mvc.perform(delete("/api/inscriptions/" + ins)).andExpect(status().isNoContent());
        mvc.perform(get("/api/inscriptions")).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void inscriptionAvecIdsManquantsOuInconnus() throws Exception {
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/inscriptions").contentType(MediaType.APPLICATION_JSON)
                .content("{\"etudiantId\":9998,\"formationId\":9999}")).andExpect(status().isNotFound());
    }

    @Test
    void recherches() throws Exception {
        long f = creerFormation("Kubernetes en pratique", 5);
        long g = creerFormation("Autre cours", 5);
        long e1 = creerEtudiant("Inscrit", "i@x.fr");
        long e2 = creerEtudiant("Autre", "o@x.fr");
        inscrire(e1, f, 201);
        inscrire(e2, g, 201);
        mvc.perform(get("/api/formations?titre=kube")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titre").value("Kubernetes en pratique"));
        mvc.perform(get("/api/etudiants?formation=KUBERNETES")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Inscrit"));
        mvc.perform(get("/api/formations/" + f + "/etudiants")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("i@x.fr"));
        mvc.perform(get("/api/formations/9999/etudiants")).andExpect(status().isNotFound());
    }

    @Test
    void supprimerUnEtudiantInscrit409() throws Exception {
        long f = creerFormation("Formation liee", 5);
        long e = creerEtudiant("Lie", "lie@x.fr");
        inscrire(e, f, 201);
        em.flush();
        em.clear();
        mvc.perform(delete("/api/etudiants/" + e)).andExpect(status().isConflict());
    }

    @Test
    void actuatorEtSwagger() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.info.title").value("UniFlow API"));
    }
}
