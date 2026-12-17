package com.productpage.studio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductPageStudioIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private String login(String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"Password@123\"}";
        String res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("token").asText();
    }

    @Test
    void fullPublishAndRollbackFlow() throws Exception {
        String editorToken = login("editor1@demo.com");
        String pubToken = login("publisher1@demo.com");

        // list products
        mvc.perform(get("/api/products").param("storefrontId", "1").header("Authorization", "Bearer " + editorToken))
            .andExpect(status().isOk());

        // save draft (product 1)
        String content = "[{\"type\":\"comparisonTable\",\"data\":{\"title\":\"Specs\",\"rows\":[[\"Weight\",\"1.2kg\"]]}}]";
        mvc.perform(put("/api/drafts").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contentJson\":\"" + content.replace("\"", "\\\"") + "\",\"schemaVersion\":1,\"version\":0}"))
            .andExpect(status().isOk());

        // stale save rejected
        mvc.perform(put("/api/drafts").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contentJson\":\"[]\",\"schemaVersion\":1,\"version\":0}"))
            .andExpect(status().isConflict());

        // submit
        mvc.perform(post("/api/drafts/submit").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("SUBMITTED"));

        // publisher requests changes
        // find revision id
        String revList = mvc.perform(get("/api/revisions").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + pubToken))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long revId = om.readTree(revList).get(0).get("id").asLong();

        mvc.perform(post("/api/revisions/" + revId + "/request-changes").param("storefrontId", "1")
                .header("Authorization", "Bearer " + pubToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"comment\":\"fix typo\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CHANGES_REQUESTED"));

        // resubmit not possible? draft still exists; editor re-saves and submits new revision
        // save draft again
        mvc.perform(put("/api/drafts").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contentJson\":\"" + content.replace("\"", "\\\"") + "\",\"schemaVersion\":1,\"version\":1}"))
            .andExpect(status().isOk());
        mvc.perform(post("/api/drafts/submit").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken))
            .andExpect(status().isOk());

        String revList2 = mvc.perform(get("/api/revisions").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + pubToken)).andReturn().getResponse().getContentAsString();
        long revId2 = om.readTree(revList2).get(0).get("id").asLong();

        // publish
        mvc.perform(post("/api/revisions/" + revId2 + "/publish").param("storefrontId", "1")
                .header("Authorization", "Bearer " + pubToken))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PUBLISHED"));

        // public page visible
        mvc.perform(get("/api/public/alpha/widget-pro"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.contentJson").exists());

        // rollback to first? first not published; publish second revision then rollback not possible? create another publish
        // second publish
        // save+submit+publish another
        mvc.perform(put("/api/drafts").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contentJson\":\"" + content.replace("\"", "\\\"") + "\",\"schemaVersion\":1,\"version\":2}"))
            .andExpect(status().isOk());
        mvc.perform(post("/api/drafts/submit").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + editorToken)).andExpect(status().isOk());
        String rl3 = mvc.perform(get("/api/revisions").param("storefrontId", "1").param("productId", "1")
                .header("Authorization", "Bearer " + pubToken)).andReturn().getResponse().getContentAsString();
        long revId3 = om.readTree(rl3).get(0).get("id").asLong();
        mvc.perform(post("/api/revisions/" + revId3 + "/publish").param("storefrontId", "1")
                .header("Authorization", "Bearer " + pubToken)).andExpect(status().isOk());

        // rollback to revId2
        mvc.perform(post("/api/products/1/rollback").param("storefrontId", "1")
                .header("Authorization", "Bearer " + pubToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"targetRevisionId\":" + revId2 + "}"))
            .andExpect(status().isOk());

        // cross-storefront permission
        String editor2Token = login("editor2@demo.com");
        mvc.perform(get("/api/products").param("storefrontId", "1").header("Authorization", "Bearer " + editor2Token))
            .andExpect(status().isForbidden());
    }

    @Test
    void invalidBlockRejected() throws Exception {
        String editorToken = login("editor1@demo.com");
        String bad = "[{\"type\":\"imageCarousel\",\"data\":{\"images\":[]}}]";
        mvc.perform(put("/api/drafts").param("storefrontId", "1").param("productId", "2")
                .header("Authorization", "Bearer " + editorToken).contentType(MediaType.APPLICATION_JSON)
                .content("{\"contentJson\":\"" + bad.replace("\"", "\\\"") + "\",\"schemaVersion\":1,\"version\":0}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void unpublishedNotPublic() throws Exception {
        String editorToken = login("editor1@demo.com");
        // product 2 has no published revision
        mvc.perform(get("/api/public/alpha/gadget-x")).andExpect(status().isNotFound());
    }
}
