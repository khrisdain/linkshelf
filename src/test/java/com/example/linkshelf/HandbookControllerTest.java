package com.example.linkshelf;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HandbookController.class)
class HandbookControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void homePageLoads() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void helloGreetsByName() throws Exception {
        mvc.perform(get("/hello").param("name", "Ana"))
                .andExpect(content().string(containsString("Hello, Ana!")));
    }

    @Test
    void docsServesAHandbookPage() throws Exception {
        mvc.perform(get("/docs").param("name", "onboarding.md"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Onboarding")));
    }

    @Test
    void missingPageIs404() throws Exception {
        mvc.perform(get("/docs").param("name", "nope.md")).andExpect(status().isNotFound());
    }

    @Test
    void loginSendsTheUserBackToAPage() throws Exception {
        mvc.perform(get("/login/done").param("next", "/docs"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/docs"));
    }

    @Test
    void aboutEscapesTheEditorName() throws Exception {
        mvc.perform(get("/about").param("editor", "<b>x</b>"))
                .andExpect(content().string(containsString("&lt;b&gt;x&lt;/b&gt;")));
    }

    @Test
    void helloEscapeHtml() throws Exception {
        mvc.perform(get("/hello").param("name", "<script>alert(1)</script>"))
            .andExpect(content().string(not(containsString("<script>"))))
            .andExpect(content().string(containsString("&lt;script&gt;")));
    }
    
    @Test
    void docsRejectsPathTraversal() throws Exception {
        mvc.perform(get("/docs").param("name", "../pom.xml")).andExpect(status().isBadRequest()); 
    }

    @Test
    void pingRejectsShellCharacters() throws Exception {
        mvc.perform(get("/ping").param("host", "example.com; cat /etc/passwd"))
            .andExpect(status().isBadRequest());
    }
}
