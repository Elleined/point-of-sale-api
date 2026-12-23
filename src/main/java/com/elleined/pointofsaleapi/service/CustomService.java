package com.elleined.pointofsaleapi.service;

public interface CustomService<T> {
    T getById(int id);
}
