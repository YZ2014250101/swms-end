package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.service.AgentService;
import com.itheima.swms_web.dto.AgentRequestDTO;
import com.itheima.swms_web.dto.AgentResponseDTO;

import jakarta.annotation.Resource;

import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Service
public class AgentServiceImpl implements AgentService {

    @Resource
    private RestTemplate restTemplate;


    private String agentServerUrl = "http://127.0.0.1:8000/api/agent/chat";

    // python agent服务地址，写在application.yml更规范
    private String AGENT_SERVER_URL = agentServerUrl;

    /**
     * 调用python agent，传入用户问题，返回ai回答
     * @param userInput 用户输入的问题
     * @return AI输出文本
     */
    @Override
    public String callAiAgent(String userInput,String token) {
        String url = "http://127.0.0.1:8000/api/agent/chat";
        AgentRequestDTO req = new AgentRequestDTO();
        req.setUser_input(userInput);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // ✅传递纯净jwt，不带Bearer
        headers.set("token", token);

        HttpEntity<AgentRequestDTO> entity = new HttpEntity<>(req, headers);
        AgentResponseDTO resp = restTemplate.postForObject(url, entity, AgentResponseDTO.class);

        if (resp != null && resp.getCode() != null && resp.getCode() == 200) {
            System.out.println(resp.getData().getAnswer());
            return resp.getData().getAnswer().trim();
        }
        return "AI智能体调用失败，请检查Python服务是否启动";
    }
}