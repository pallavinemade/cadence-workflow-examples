package com.pallavi.cadence_workflow_examples;

import com.uber.cadence.client.WorkflowClient;
import com.uber.cadence.client.WorkflowClientOptions;
import com.uber.cadence.serviceclient.ClientOptions;
import com.uber.cadence.serviceclient.WorkflowServiceGrpc;
import com.uber.cadence.worker.Worker;
import com.uber.cadence.worker.WorkerFactory;
import com.uber.cadence.workflow.WorkflowMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.net.Socket;

public class GettingStarted {
    private static final Logger logger = LoggerFactory.getLogger(GettingStarted.class);
    private static final String DOMAIN = System.getenv().getOrDefault("CADENCE_DOMAIN", "test-domain");
    private static final String TASK_LIST = "HelloWorldTaskList";
    private static final String CADENCE_HOST = System.getenv().getOrDefault("CADENCE_HOST", "127.0.0.1");
    private static final int CADENCE_PORT = Integer.parseInt(System.getenv().getOrDefault("CADENCE_PORT", "7833"));

    public interface HelloWorld {
        @WorkflowMethod
        String sayHello(String name);
    }

    public static class HelloWorldImpl implements HelloWorld {
        @Override
        public String sayHello(String name) {
            String result = "Hello " + name + "!";
            logger.info("{}", result);
            return result;
        }
    }

    public static void main(String[] args) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(CADENCE_HOST, CADENCE_PORT), 2000);
        } catch (Exception exception) {
            throw new IllegalStateException("Cadence server is unavailable at "
                    + CADENCE_HOST + ":" + CADENCE_PORT
                    + ". Start Cadence before running the worker.", exception);
        }

        ClientOptions clientOptions = ClientOptions.newBuilder()
                .setHost(CADENCE_HOST)
                .setPort(CADENCE_PORT)
                .build();
        WorkflowServiceGrpc service = new WorkflowServiceGrpc(clientOptions);
        WorkflowClient workflowClient = WorkflowClient.newInstance(
                service,
                WorkflowClientOptions.newBuilder().setDomain(DOMAIN).build());

        WorkerFactory factory = WorkerFactory.newInstance(workflowClient);
        Worker worker = factory.newWorker(TASK_LIST);
        worker.registerWorkflowImplementationTypes(HelloWorldImpl.class);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            factory.shutdown();
            service.close();
        }));

        factory.start();
        logger.info("HelloWorld worker started on task list {}", TASK_LIST);
    }
}
