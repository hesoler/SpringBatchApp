package com.example.batchapp;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class TextItemProcessor implements ItemProcessor<String, String> {
    @Override
    public String process(String message) throws Exception {
        return message.replaceAll("\\d", "*");
    }
}
