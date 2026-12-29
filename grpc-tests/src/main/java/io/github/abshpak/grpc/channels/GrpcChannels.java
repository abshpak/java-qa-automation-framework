package io.github.abshpak.grpc.channels;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.qameta.allure.grpc.AllureGrpc;

/**
 * Creates connections to gRPC services; every call through them is attached to the Allure report.
 */
public final class GrpcChannels {

    private GrpcChannels() {
    }

    /**
     * Opens a channel without TLS, for services running in local containers.
     */
    public static ManagedChannel plaintext(String host, int port) {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .intercept(allureInterceptor())
                .build();
    }

    // An error status can be the expected result, so the test decides whether it is a failure
    private static AllureGrpc allureInterceptor() {
        return AllureGrpc.builder()
                .markStepFailedOnNonZeroCode(false)
                .build();
    }
}
