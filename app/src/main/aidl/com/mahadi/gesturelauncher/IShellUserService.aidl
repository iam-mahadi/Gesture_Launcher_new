package com.mahadi.gesturelauncher;

interface IShellUserService {
    void destroy();
    String runCommand(String command);
}
