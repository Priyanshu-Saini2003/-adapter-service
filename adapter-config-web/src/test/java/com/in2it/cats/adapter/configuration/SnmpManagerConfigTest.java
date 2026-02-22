package com.in2it.cats.adapter.configuration;

import com.in2it.cats.adapter.configuration.SnmpManagerConfig;
import org.junit.jupiter.api.Test;
import org.snmp4j.Snmp;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

public class SnmpManagerConfigTest {

    @Configuration
    static class TestConfig {
        @Bean(name = "testAdvancedSnmpSession")
        public Snmp advancedSnmpSession() throws Exception {
            DefaultUdpTransportMapping transport = new DefaultUdpTransportMapping();
            Snmp snmp = new Snmp(transport);
            transport.listen();
            return snmp;
        }
    }

    ApplicationContextRunner context = new ApplicationContextRunner().withUserConfiguration(SnmpManagerConfig.class, TestConfig.class);

    @Test
    public void should_check_presence_of_snmp_bean() {
        context.run(it -> {
            assertThat(it.containsBean("advancedSnmpSession")).isTrue();
            assertThat(it.containsBean("testAdvancedSnmpSession")).isTrue();
            assertThat(it.getBean("advancedSnmpSession")).isInstanceOf(Snmp.class);
            assertThat(it.getBean("testAdvancedSnmpSession")).isInstanceOf(Snmp.class);
        });
    }
}