package com.example.messenger.services;

import com.example.messenger.dto.MessageDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MyService<T> {

    T getById(Integer id);

    List<T> getAll();

    void create(T item);

    void create(T item, Integer chatId);

    void update(Integer id, T item);

    void deleteById(Integer id);
}
