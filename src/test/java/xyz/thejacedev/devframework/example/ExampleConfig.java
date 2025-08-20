package xyz.thejacedev.devframework.example;

import xyz.thejacedev.devframework.config.annotation.Configurable;
import xyz.thejacedev.devframework.config.type.ConfigurationType;

@Configurable(fileFormat = ConfigurationType.YAML, fileName = "example.yml")
public class ExampleConfig {
    public boolean enabled = true;
    public String message = "Hello, World!";
    public int maxPlayers = 100;
}
