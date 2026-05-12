package com.myapps.hub.budget.mapper;

import com.myapps.hub.budget.dto.TransactionRequest;
import com.myapps.hub.budget.dto.TransactionResponse;
import com.myapps.hub.budget.entity.Transaction;
import com.myapps.hub.shared.mapper.EntityMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TransactionMapper extends EntityMapper<Transaction, TransactionResponse> {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Transaction toEntity(TransactionRequest request);

    @Mapping(target = "userId", source = "user.id")
    TransactionResponse toDto(Transaction transaction);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(TransactionRequest request, @MappingTarget Transaction transaction);
}
