package com.example.service.impl;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class ExecService {

    public String TestPing(String host,int count) throws Exception{

        ProcessBuilder processBuilder = new ProcessBuilder(
                "ping.exe",
                host,
                "-n",
                String.valueOf(count)
        );

        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        StringBuilder output = new StringBuilder();
        try(BufferedReader reader = new BufferedReader
                (new InputStreamReader(process.getInputStream(),"GBK"))){
            String line;
            while((line = reader.readLine()) != null){
                output.append(line).append(System.lineSeparator());
            }
        }

        int exitCode = process.waitFor();

        if (exitCode == 0){
            return output.toString();
        } else{
            throw new RuntimeException("Ping failed");
        }
    }
}
