package com.projecty.platform.external.mail.service.impl;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

import com.projecty.platform.external.mail.config.NotificationProperties;
import com.projecty.platform.external.mail.constants.MailConstants;
import com.projecty.platform.external.mail.dto.EmailMessageDTO;
import com.projecty.platform.external.mail.service.MailService;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Hands the email to the Notification service, which stores it, sends it (through the portal's own account when it has
 * one) and retries a failed send. Throws when the Notification service cannot be reached or refuses the request.
 */
@Service
public class NotificationMailServiceImpl implements MailService {

	private final RestClient client;

	private final NotificationProperties properties;

	public NotificationMailServiceImpl(NotificationProperties properties) {
		this.properties = properties;
		HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofMillis(MailConstants.TIMEOUT_MILLIS))
			.build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(Duration.ofMillis(MailConstants.TIMEOUT_MILLIS));
		this.client = RestClient.builder().baseUrl(properties.baseUrl()).requestFactory(factory).build();
	}

	@Override
	public void send(EmailMessageDTO message) {
		Map<String, Object> body = Map.of("templateKey", MailConstants.GENERIC_TEMPLATE, "to", message.to(), "params",
				Map.of(MailConstants.PARAM_SUBJECT, message.subject(), MailConstants.PARAM_MESSAGE, message.message(),
						MailConstants.PARAM_ACTION_LABEL, message.actionLabel(), MailConstants.PARAM_ACTION_URL,
						message.actionUrl()));
		this.client.post()
			.uri(MailConstants.EMAIL_PATH)
			.header(MailConstants.SERVICE_KEY_HEADER, this.properties.serviceKey())
			.body(body)
			.retrieve()
			.toBodilessEntity();
	}

}
