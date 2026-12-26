package org.opensv.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "request_log")
public class RequestLog {

	@Id
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "virtual_service_id")
	private VirtualService virtualService;

	@Column(nullable = false, length = 10)
	private String httpMethod;

	@Column(nullable = false, length = 1000)
	private String requestUrl;

	@Column(columnDefinition = "text")
	private String requestHeaders;

	@Column(columnDefinition = "text")
	private String requestBody;

	private Integer responseStatus;

	@Column(columnDefinition = "text")
	private String responseBody;

	private Integer durationMs;

	@Column(nullable = false)
	private Instant occurredAt;

	@Column(length = 80)
	private String engineRequestId;

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public VirtualService getVirtualService() {
		return virtualService;
	}

	public void setVirtualService(VirtualService virtualService) {
		this.virtualService = virtualService;
	}

	public String getHttpMethod() {
		return httpMethod;
	}

	public void setHttpMethod(String httpMethod) {
		this.httpMethod = httpMethod;
	}

	public String getRequestUrl() {
		return requestUrl;
	}

	public void setRequestUrl(String requestUrl) {
		this.requestUrl = requestUrl;
	}

	public String getRequestHeaders() {
		return requestHeaders;
	}

	public void setRequestHeaders(String requestHeaders) {
		this.requestHeaders = requestHeaders;
	}

	public String getRequestBody() {
		return requestBody;
	}

	public void setRequestBody(String requestBody) {
		this.requestBody = requestBody;
	}

	public Integer getResponseStatus() {
		return responseStatus;
	}

	public void setResponseStatus(Integer responseStatus) {
		this.responseStatus = responseStatus;
	}

	public String getResponseBody() {
		return responseBody;
	}

	public void setResponseBody(String responseBody) {
		this.responseBody = responseBody;
	}

	public Integer getDurationMs() {
		return durationMs;
	}

	public void setDurationMs(Integer durationMs) {
		this.durationMs = durationMs;
	}

	public Instant getOccurredAt() {
		return occurredAt;
	}

	public void setOccurredAt(Instant occurredAt) {
		this.occurredAt = occurredAt;
	}

	public String getEngineRequestId() {
		return engineRequestId;
	}

	public void setEngineRequestId(String engineRequestId) {
		this.engineRequestId = engineRequestId;
	}
}
