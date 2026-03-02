package com.example.controller.Exec;

import com.example.service.impl.ExecService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/exec")
public class ExecController {

    @Autowired
    ExecService execService;

    @RequestMapping("/test")
    public String test() throws Exception {
        return execService.TestPing("192.168.1.1", 4);
    }
}
