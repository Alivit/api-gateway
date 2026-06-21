package com.minispring.apigateway.mapper;

import com.minispring.apigateway.dto.AuthRegisterRequestDto;
import com.minispring.apigateway.dto.RegisterRequestDto;
import com.minispring.apigateway.dto.RegisterResponseDto;
import com.minispring.apigateway.dto.UserPIIRequestDto;
import com.minispring.apigateway.dto.UserPIIResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GatewayMapper {

    AuthRegisterRequestDto toAuthRegisterRequest(RegisterRequestDto dto);

    UserPIIRequestDto toUserPIIRequest(RegisterRequestDto dto, UUID id);

    @Mapping(target = "userId", source = "dto.id")
    RegisterResponseDto toRegisterResponse(UserPIIResponseDto dto, String login);
}
