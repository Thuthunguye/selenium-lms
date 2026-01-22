package com.devteria.identity_service.controller;

import com.devteria.identity_service.dto.request.UserCreationRequest;
import com.devteria.identity_service.dto.response.UserResponse;
import com.devteria.identity_service.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.loader.ast.spi.Loadable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDate;

@Slf4j
@SpringBootTest
//tạo đc mock request tới controller
@AutoConfigureMockMvc
public class UserControllerTest {
    @Autowired
//    MockMvc sẽ gọi tới api
    private MockMvc mockMvc;

    @MockBean
//    create user gọi tới userservice với hàm createuser vì phạm vi chỉ test trong cái class ko gọi đến service -> sẽ phải mock
    private UserService userService;

//    đầu vào đầu ra
    private UserCreationRequest request;
    private UserResponse userResponse;
    private LocalDate dob;

    @BeforeEach
//    biến chạy trc test
    void initData(){
        dob = LocalDate.of(1990, 1 , 1 );
        request = UserCreationRequest.builder()
                .username("admin")
                .firstName("Admin")
                .lastName("NG")
                .password("12345678")
                .dob(dob)
                .build();

        userResponse = UserResponse.builder()
                .id("81feb493")
                .username("admin")
                .firstName("Admin")
                .lastName("NG")
                .dob(dob)
                .build();
    }

//    TH1: thêm với các tt đúng
    @Test
    void createUser_validRequest_success() throws Exception {
        //GIVEN(những dữ liệu đầu vào mà ta đã biết trước và ta dự đoán nó sẽ ra như vậy là 2 cái request và response
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        String content = objectMapper.writeValueAsString(request); //chuyển obj request thành 1 chuỗi json

        //mock usersevice
        Mockito.when(userService.createUser(ArgumentMatchers.any()))
                        .thenReturn(userResponse); // thay vì gọi service trả về trực tiếp userresponse

        //WHEN(khi nào test j request api nào -> tạo request ) //THEN(khi when xảy ra cra expect điều j
        mockMvc.perform(MockMvcRequestBuilders
                .post("/users")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                //là body (request)
                .content(content))
                .andExpect(MockMvcResultMatchers.status().isOk()) //http
                .andExpect(MockMvcResultMatchers.jsonPath("code")
                        .value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.id").value("81feb493")
        );
    }

    @Test
        //
    void createUser_usernameInvalid_fail() throws Exception {
        // GIVEN
        request.setUsername("ad");
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        String content = objectMapper.writeValueAsString(request);

        // WHEN, THEN
        mockMvc.perform(MockMvcRequestBuilders.post("/users")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Username must be at least 3 characters"));
    }
}
