package com.myapps.hub.budget.mapper;

import com.myapps.hub.budget.dto.TransactionRequest;
import com.myapps.hub.budget.dto.TransactionResponse;
import com.myapps.hub.budget.entity.Transaction;
import com.myapps.hub.user.entity.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-12T01:56:48+0100",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Ubuntu)"
)
@Component
public class TransactionMapperImpl implements TransactionMapper {

    @Override
    public Transaction toEntity(TransactionResponse dto) {
        if ( dto == null ) {
            return null;
        }

        Transaction transaction = new Transaction();

        transaction.setId( dto.id() );
        transaction.setLabel( dto.label() );
        transaction.setAmount( dto.amount() );
        transaction.setCategory( dto.category() );
        transaction.setTransactionDate( dto.transactionDate() );
        transaction.setCreatedAt( dto.createdAt() );

        return transaction;
    }

    @Override
    public List<TransactionResponse> toDtoList(List<Transaction> entities) {
        if ( entities == null ) {
            return null;
        }

        List<TransactionResponse> list = new ArrayList<TransactionResponse>( entities.size() );
        for ( Transaction transaction : entities ) {
            list.add( toDto( transaction ) );
        }

        return list;
    }

    @Override
    public Transaction toEntity(TransactionRequest request) {
        if ( request == null ) {
            return null;
        }

        Transaction transaction = new Transaction();

        transaction.setLabel( request.label() );
        transaction.setAmount( request.amount() );
        transaction.setCategory( request.category() );
        transaction.setTransactionDate( request.transactionDate() );

        return transaction;
    }

    @Override
    public TransactionResponse toDto(Transaction transaction) {
        if ( transaction == null ) {
            return null;
        }

        Long userId = null;
        Long id = null;
        String label = null;
        BigDecimal amount = null;
        Transaction.TransactionCategory category = null;
        Instant transactionDate = null;
        Instant createdAt = null;

        userId = transactionUserId( transaction );
        id = transaction.getId();
        label = transaction.getLabel();
        amount = transaction.getAmount();
        category = transaction.getCategory();
        transactionDate = transaction.getTransactionDate();
        createdAt = transaction.getCreatedAt();

        TransactionResponse transactionResponse = new TransactionResponse( id, userId, label, amount, category, transactionDate, createdAt );

        return transactionResponse;
    }

    @Override
    public void updateEntity(TransactionRequest request, Transaction transaction) {
        if ( request == null ) {
            return;
        }

        transaction.setLabel( request.label() );
        transaction.setAmount( request.amount() );
        transaction.setCategory( request.category() );
        transaction.setTransactionDate( request.transactionDate() );
    }

    private Long transactionUserId(Transaction transaction) {
        User user = transaction.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getId();
    }
}
