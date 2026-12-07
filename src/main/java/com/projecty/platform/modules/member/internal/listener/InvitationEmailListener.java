package com.projecty.platform.modules.member.internal.listener;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import com.projecty.platform.common.config.AppProperties;
import com.projecty.platform.external.mail.dto.EmailMessageDTO;
import com.projecty.platform.external.mail.service.MailService;
import com.projecty.platform.modules.member.internal.constants.MemberConstants;
import com.projecty.platform.modules.member.internal.event.InvitationIssuedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Emails the invitation link once the invitation is committed. A mail failure is logged; the admin can
 * resend from the user list.
 */
@Component
public class InvitationEmailListener {

	private static final Logger logger = LoggerFactory.getLogger(InvitationEmailListener.class);

	private final MailService mailService;

	private final AppProperties appProperties;

	public InvitationEmailListener(MailService mailService, AppProperties appProperties) {
		this.mailService = mailService;
		this.appProperties = appProperties;
	}

	@TransactionalEventListener
	public void onInvitationIssued(InvitationIssuedEvent event) {
		String link = this.appProperties.frontendUrl() + "/" + MemberConstants.INVITE_PAGE + "?token="
				+ URLEncoder.encode(event.token(), StandardCharsets.UTF_8);
		String subject = MemberConstants.EMAIL_INVITE_SUBJECT.formatted(event.portalName());
		String intro = MemberConstants.EMAIL_INVITE_INTRO.formatted(event.inviterName(), event.portalName(),
				event.profileName());
		try {
			this.mailService.send(new EmailMessageDTO(event.email(), subject,
					intro + " " + MemberConstants.EMAIL_INVITE_FOOTER, MemberConstants.EMAIL_INVITE_ACTION, link));
		}
		catch (RuntimeException ex) {
			logger.warn("Could not send the invitation email to {}", event.email(), ex);
		}
	}

}
