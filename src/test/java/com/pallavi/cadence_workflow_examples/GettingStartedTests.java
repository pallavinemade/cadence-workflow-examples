package com.pallavi.cadence_workflow_examples;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GettingStartedTests {
    @Test
    void saysHello() {
        GettingStarted.HelloWorldImpl helloWorld = new GettingStarted.HelloWorldImpl();

        assertEquals("Hello Cadence!", helloWorld.sayHello("Cadence"));
    }
}
