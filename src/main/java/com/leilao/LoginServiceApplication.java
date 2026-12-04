package com.leilao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LoginServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                LoginServiceApplication.class,
       package com.leilao;

import com.leilao.common.EventoDTO;

import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@RegisterReflectionForBinding(EventoDTO.class)
public class LoginServiceApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                LoginServiceApplication.class,
                args
        );
    }
}         args
        );
    }
}