package org.opensv.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "api_mapping")
public class ApiMapping extends AuditedEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "virtual_service_id", nullable = false)
	private VirtualService virtualService;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private HttpMethodName httpMethod;

	@Column(nullable = false, length = 500)
	private String urlPattern;

	@Column(columnDefinition = "text")
	private String queryParameters;

	@Column(columnDefinition = "text")
	private String requestHeaders;

	@Column(columnDefinition = "text")
	private String bodyPattern;

	@Column(nullable = false)
	private int responseStatus;

	@Column(columnDefinition = "text")
	private String responseHeaders;

	@Column(columnDefinition = "text")
	private String responseBody;

	@Column(nullable = false)
	private int fixedDelayMs;

	@Column(nullable = false)
	private int priority;

	@Column(length = 40)
	private String faultType;

	@Column(nullable = false)
	private boolean templatingEnabled;

	public VirtualService getVirtualService() {
		return virtualService;
	}

	public void setVirtualService(VirtualService virtualService) {
		this.virtualService = virtualService;
	}

	public HttpMethodName getHttpMethod() {
		return httpMethod;
	}

	public void setHttpMethod(HttpMethodName httpMethod) {
		this.httpMethod = httpMethod;
	}

	public String getUrlPattern() {
		return urlPattern;
	}

	public void setUrlPattern(String urlPattern) {
		this.urlPattern = urlPattern;
	}

	public String getQueryParameters() {
		return queryParameters;
	}

	public void setQueryParameters(String queryParameters) {
		this.queryParameters = queryParameters;
	}

	public String getRequestHeaders() {
		return requestHeaders;
	}

	public void setRequestHeaders(String requestHeaders) {
		this.requestHeaders = requestHeaders;
	}

	public String getBodyPattern() {
		return bodyPattern;
	}

	public void setBodyPattern(String bodyPattern) {
		this.bodyPattern = bodyPattern;
	}

	public int getResponseStatus() {
		return responseStatus;
	}

	public void setResponseStatus(int responseStatus) {
		this.responseStatus = responseStatus;
	}

	public String getResponseHeaders() {
		return responseHeaders;
	}

	public void setResponseHeaders(String responseHeaders) {
		this.responseHeaders = responseHeaders;
	}

	public String getResponseBody() {
		return responseBody;
	}

	public void setResponseBody(String responseBody) {
		this.responseBody = responseBody;
	}

	public int getFixedDelayMs() {
		return fixedDelayMs;
	}

	public void setFixedDelayMs(int fixedDelayMs) {
		this.fixedDelayMs = fixedDelayMs;
	}

	public int getPriority() {
		return priority;
	}

	public void setPriority(int priority) {
		this.priority = priority;
	}

	public String getFaultType() {
		return faultType;
	}

	public void setFaultType(String faultType) {
		this.faultType = faultType;
	}

	public boolean isTemplatingEnabled() {
		return templatingEnabled;
	}

	public void setTemplatingEnabled(boolean templatingEnabled) {
		this.templatingEnabled = templatingEnabled;
	}
}
