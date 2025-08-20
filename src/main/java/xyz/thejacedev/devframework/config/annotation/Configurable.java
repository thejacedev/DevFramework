package xyz.thejacedev.devframework.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import xyz.thejacedev.devframework.config.type.ConfigurationType;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Configurable {
    ConfigurationType fileFormat();
    String fileName();
}


