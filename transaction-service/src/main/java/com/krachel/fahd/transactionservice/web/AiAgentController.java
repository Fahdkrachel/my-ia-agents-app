package com.krachel.fahd.transactionservice.web;

import com.krachel.fahd.transactionservice.agents.TransactionIaAgent;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@CrossOrigin("*")
public class AiAgentController {
    private TransactionIaAgent transactionIaAgent;

    public AiAgentController(TransactionIaAgent transactionIaAgent) {
        this.transactionIaAgent = transactionIaAgent;
    }
    @GetMapping(
            value = "/askAgent",
            produces = "text/plain;charset=UTF-8"
    )
    public Flux<String> chat(
            @RequestParam(defaultValue = "Bonjour") String question) {

        return transactionIaAgent.chat(question);
    }
}
