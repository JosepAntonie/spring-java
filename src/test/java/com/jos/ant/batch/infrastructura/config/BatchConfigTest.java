package com.jos.ant.batch.infrastructura.config;

import com.jos.ant.batch.infrastructure.config.BatchConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class BatchConfigTest
{
    private BatchConfig batchConfig;

    @BeforeEach
    void setUp()
    {
        batchConfig = new BatchConfig();
    }

    @Test
    void dataSourceInitializer()
    {
        assertNotNull( batchConfig.dataSourceInitializer( mock( DataSource.class ) ) );
    }
}
