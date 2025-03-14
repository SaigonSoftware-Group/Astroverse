package com.account.account_service.grpc.server;

import net.devh.boot.grpc.server.service.GrpcService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.AuthServiceGrpc.AuthServiceImplBase;
import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;
import com.account.account_service.dtos.response.VerifyLoginResDTO;
import com.account.account_service.services.AccountService;
import com.astro.shared.grpc.LoginRequest;
import com.astro.shared.grpc.LoginResponse;
import com.astro.shared.grpc.RegisterRequest;
import com.astro.shared.grpc.RegisterResponse;

import io.grpc.stub.StreamObserver;

@GrpcService
public class Server extends AuthServiceImplBase {
    @Autowired
    private AccountService accountService;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void login(final LoginRequest request,
            final StreamObserver<LoginResponse> responseObserver) {
        // final String sequenceName = request.getSequenceName();
        VerifyLoginResDTO DTO = accountService.findOneByUsername(request.getUsername(), VerifyLoginResDTO.class);
        // verify hased password
        final LoginResponse response = LoginResponse.newBuilder().setSuccess(false).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void register(final RegisterRequest request,
            final StreamObserver<RegisterResponse> responseObserver) {
        AccountCreateResDTO DTO = accountService.save(modelMapper.map(request, AccountCreateReqDTO.class));
        final RegisterResponse response = RegisterResponse.newBuilder().setSuccess(false).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

}