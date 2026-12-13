package com.samcheok.ev;

import com.samcheok.ev.dao.UserDao;
import com.samcheok.ev.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SamcheokEvWebApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserDao userDao;

    @Test
    void restApiDiagnosisAndStationsReturnJson() throws Exception {
        mockMvc.perform(get("/api/diagnosis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStations").isNumber())
                .andExpect(jsonPath("$.meanChargersPerRegion").isNumber())
                .andExpect(jsonPath("$.regionList.length()").value(12));

        mockMvc.perform(get("/api/stations").param("regionId", "1").param("speedType", "FAST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].regionName").value("교동"));

        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reportId").isNumber());
    }

    @Test
    void excelDownloadEndpointReturnsValidXlsx() throws Exception {
        mockMvc.perform(get("/diagnosis/export/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("samcheok_ev_diagnosis_report.xlsx")))
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    void authInterceptorBlocksAnonymousAndMemberFromAdminSync() throws Exception {
        // 비로그인 사용자 차단
        mockMvc.perform(get("/sync"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/auth/login*"));

        // 일반 회원 차단
        User member = userDao.findByUsername("member1").orElseThrow();
        MockHttpSession memberSession = new MockHttpSession();
        memberSession.setAttribute("loginUser", member);

        mockMvc.perform(get("/sync").session(memberSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/?error=*"));
    }

    @Test
    void adminSessionCanTriggerSyncViaPost() throws Exception {
        User admin = userDao.findByUsername("admin").orElseThrow();
        MockHttpSession adminSession = new MockHttpSession();
        adminSession.setAttribute("loginUser", admin);

        mockMvc.perform(post("/sync/run").param("forceSample", "true").session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sync"));
    }
}
