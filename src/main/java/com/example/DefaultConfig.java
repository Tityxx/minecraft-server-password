package com.example;

import java.util.ArrayList;
import java.util.List;

public class DefaultConfig {
    public String password = "change_password";
    public int maxAttempts = 3;
    public int loginTimeoutSeconds = 30;
    public List<String> adminPlayers = new ArrayList<>();
}