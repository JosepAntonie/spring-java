package com.jos.ant.batch.infrastructure.adapter.out.batch.reader;

import com.jos.ant.user.infrastructure.adapter.out.persistence.entity.PersonEntity;
import com.jos.ant.user.infrastructure.adapter.out.persistence.jpa.PersonJpa;
import lombok.extern.log4j.Log4j2;
import org.springframework.batch.infrastructure.item.data.RepositoryItemReader;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Log4j2
@Configuration
public class BirthdayItemReader
{
    @Bean
    public RepositoryItemReader<PersonEntity> birthdayPersonItemReader(PersonJpa personJpa, Clock clock )
    {
        log.info( "{} -> birthdayPersonItemReader", getClass().getSimpleName() );
        LocalDate today = LocalDate.now( clock );
        return new RepositoryItemReaderBuilder<PersonEntity>()
                .name( "birthdayPersonItemReader" )
                .repository( personJpa )
                .methodName( "findAllBirthdayByToday" )
                .arguments( List.of( today.getMonthValue(), today.getDayOfMonth() ) )
                .pageSize( 50 )
                .sort( Sort.by( Sort.Order.asc( "personId" ) ) )
                .build();
    }
}
