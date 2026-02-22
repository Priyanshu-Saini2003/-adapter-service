package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.ResponseDTO;

public interface TaskService {

    public ResponseDTO createTask(String ruleName,String name);

    public void destroyTask(String ruleName);

    public ResponseDTO launchTask(String ruleName,String name);

    public void scheduleTask(String ruleName,String name);

    public void unschedule(String ruleName);
}
