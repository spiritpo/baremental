package com.example.baremental.Executor;

import ch.ethz.ssh2.Connection;
import ch.ethz.ssh2.Session;
import ch.ethz.ssh2.StreamGobbler;
import com.example.baremental.Exception.SshCommandException;
import com.example.baremental.Properties.SshProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
//import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;


//创建ssh工具类
@Slf4j
@Component
public class SshExecutor {

    private final SshProperties sshProperties;

    @Autowired
    public SshExecutor(SshProperties sshProperties) {
        this.sshProperties = sshProperties;
    }

    public Session createSession()   {
        String ip = sshProperties.getHost();
        int port = sshProperties.getPort();
        String LiuxUser = sshProperties.getUsername();
        String LiuxPawd = sshProperties.getPassword();
        Connection conn = new Connection(ip,port);
        try {
            conn.connect();
            boolean b = conn.authenticateWithPassword(LiuxUser, LiuxPawd);
            if (b) {
                Session session = conn.openSession();
                return session;
            }
            conn.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public String executeCommand(String command) throws Exception {
        System.out.println("3");
        System.out.println(command);
        return executeCommand(createSession(), command);
    }

    // 针对单个对象的解析
    public <T> T executeCommand(String command, Class<T> responseType) throws Exception {
        System.out.println("4");
        System.out.println(command);
        String jsonOutput = executeCommand(command);
        return parseJsonResponse(jsonOutput, responseType);
    }

    // 针对集合/复杂类型的解析
    private <T> T parseJsonResponse(String json, Class<T> responseType) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            System.out.println("1");
            System.out.println(json);
            return mapper.readValue(json, responseType);
        } catch (Exception e) {
            System.out.println("2");
            System.out.println(json);
            throw new SshCommandException("JSON parse error: " + e.getMessage(), json);
        }
    }


    public String executeCommand(Session session, String command) throws Exception {

//        System.out.println("3");
        session.execCommand(command);
//        BufferedReader reader = new BufferedReader(new InputStreamReader(new StreamGobbler(session.getStdout())));
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new StreamGobbler(session.getStdout()))) ) {

            StringBuilder output = new StringBuilder();
            String line;

            // 逐行读取输出
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            Thread.sleep(200);
            int exitStatus = session.getExitStatus();
            if (exitStatus != 0) {
                throw new SshCommandException("Command failed with exit code: " + exitStatus, output.toString());
            }

            return output.toString();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("SSH command execution failed", e);
        }

    }

    }
