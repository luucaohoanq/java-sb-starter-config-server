package com.lcaohoanq.configserver;

import com.lcaohoanq.configserver.configs.CRLFLogConverter;
import io.micrometer.common.util.StringUtils;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableConfigServer
public class ConfigServer {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigServer.class);

    private final Environment env;

    public ConfigServer(Environment env) {
        this.env = env;
    }

    public static void main(String[] args) {
        var env = SpringApplication.run(ConfigServer.class, args);
        logApplicationStartup(env.getEnvironment());
    }

    private static void logApplicationStartup(Environment env) {
        String protocol =
            Optional.ofNullable(env.getProperty("server.ssl.key-store"))
                .map(key -> "https")
                .orElse("http");
        String applicationName = env.getProperty("spring.application.name");
        String serverPort = env.getProperty("server.port");
        String contextPath =
            Optional.ofNullable(env.getProperty("server.servlet.context-path"))
                .filter(StringUtils::isNotBlank)
                .orElse("/");
        String hostAddress = "localhost";
        try {
            hostAddress = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            LOG.warn("The host name could not be determined, using `localhost` as fallback");
        }
        LOG.info(
            CRLFLogConverter.CRLF_SAFE_MARKER,
            """

                    ----------------------------------------------------------
                    \tApplication '{}' is running! Access URLs:
                    \tLocal: \t\t{}://localhost:{}{}
                    \tExternal: \t{}://{}:{}{}
                    \tProfile(s): \t{}
                    ----------------------------------------------------------""",
            applicationName,
            protocol,
            serverPort,
            contextPath,
            protocol,
            hostAddress,
            serverPort,
            contextPath,
            env.getActiveProfiles().length == 0 ? env.getDefaultProfiles() : env.getActiveProfiles());
    }

}
