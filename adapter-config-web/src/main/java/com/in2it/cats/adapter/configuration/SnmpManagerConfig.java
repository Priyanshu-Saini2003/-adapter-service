package com.in2it.cats.adapter.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.snmp4j.Snmp;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SnmpManagerConfig {

    private static final Logger logger = LoggerFactory.getLogger(SnmpManagerConfig.class);

    /**
     * Bean for managing SNMP communication.
     * Sets up the transport and ensures the manager listens for incoming messages.
     */
    @Bean
    public Snmp advancedSnmpSession() throws Exception {
        try {
            DefaultUdpTransportMapping transport = new DefaultUdpTransportMapping();
            Snmp snmp = new Snmp(transport);
            transport.listen();
            logger.info("SNMP transport is listening for messages.");
            return snmp;

        } catch (Exception e) {
            logger.error("Error initializing SNMP transport: {}", e.getMessage(), e);
            throw e;
        }
    }
}
