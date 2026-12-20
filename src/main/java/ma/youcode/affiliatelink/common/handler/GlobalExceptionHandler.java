package ma.youcode.affiliatelink.common.handler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import ma.youcode.affiliatelink.common.exception.AffiliateLinkNotFoundException;
import ma.youcode.affiliatelink.common.exception.CampaignBudgetNotFoundException;
import ma.youcode.affiliatelink.common.exception.CampaignNotAvailableException;
import ma.youcode.affiliatelink.common.exception.CampaignNotFoundException;
import ma.youcode.affiliatelink.common.exception.CommissionAlreadyProcessedException;
import ma.youcode.affiliatelink.common.exception.CommissionNotFoundException;
import ma.youcode.affiliatelink.common.exception.IncompatibleConversionException;
import ma.youcode.affiliatelink.common.exception.InvalidRejectionReasonException;
import ma.youcode.affiliatelink.common.exception.ParticipationAlreadyExistsException;
import ma.youcode.affiliatelink.common.exception.ParticipationNotFoundException;
import ma.youcode.affiliatelink.common.exception.PostbackRateLimitException;
import ma.youcode.affiliatelink.common.exception.PublisherNotActiveException;
import ma.youcode.affiliatelink.common.exception.UnauthorizedCampaignAccessException;
import ma.youcode.affiliatelink.common.exception.AccountNotActiveException;
import ma.youcode.affiliatelink.common.exception.BusinessException;
import ma.youcode.affiliatelink.common.exception.InvalidCredentialsException;
import ma.youcode.affiliatelink.common.exception.InvalidTokenException;
import ma.youcode.affiliatelink.common.exception.ResourceNotFoundException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

        private ProblemDetail buildProblem(HttpStatus status, String title, String detail, WebRequest request) {
                ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

                problem.setTitle(title);
                problem.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));
                problem.setProperty("timestamp", OffsetDateTime.now());

                return problem;
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(buildProblem(HttpStatus.NOT_FOUND, "Resource Not Found", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(InvalidCredentialsException.class)
        public ResponseEntity<ProblemDetail> handleInvalidCredentials(InvalidCredentialsException ex,
                        WebRequest request) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(buildProblem(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request));
        }

        @ExceptionHandler(AccountNotActiveException.class)
        public ResponseEntity<ProblemDetail> handleAccountNotActive(AccountNotActiveException ex, WebRequest request) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(buildProblem(HttpStatus.FORBIDDEN, "Account Not Active", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
                String detail = ex.getBindingResult().getFieldErrors().stream()
                                .map(error -> error.getField() + ": " + error.getDefaultMessage()).findFirst()
                                .orElse("Validation failed");

                return ResponseEntity.badRequest()
                                .body(buildProblem(HttpStatus.BAD_REQUEST, "Validation Error", detail, request));
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ProblemDetail> handleInvalidBody(HttpMessageNotReadableException ex, WebRequest request) {
                return ResponseEntity.badRequest().body(buildProblem(HttpStatus.BAD_REQUEST, "Invalid Request Body",
                                "The request body is missing or has an invalid format.", request));
        }

        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex,
                        WebRequest request) {
                return ResponseEntity.badRequest()
                                .body(buildProblem(HttpStatus.BAD_REQUEST, "Constraint Violation", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(BusinessException.class)
        public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex, WebRequest request) {
                return ResponseEntity.badRequest()
                                .body(buildProblem(HttpStatus.BAD_REQUEST, "Business Error", ex.getMessage(), request));
        }

        // @ExceptionHandler(Exception.class)
        // public ResponseEntity<ProblemDetail> handleGeneral(Exception ex, WebRequest
        // request) {
        // return
        // ResponseEntity.internalServerError().body(buildProblem(HttpStatus.INTERNAL_SERVER_ERROR,
        // "Internal Server Error", "An unexpected error occurred.", request));
        // }

        @ExceptionHandler(InvalidTokenException.class)
        public ResponseEntity<ProblemDetail> handleInvalidToken(InvalidTokenException ex, WebRequest request) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(buildProblem(HttpStatus.UNAUTHORIZED, "Invalid Token", ex.getMessage(), request));
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(buildProblem(HttpStatus.FORBIDDEN, "Access Denied",
                                                "You do not have permission to access this resource.", request));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ProblemDetail> handleUnexpectedException(
                        Exception ex,
                        HttpServletRequest request) {

                log.error(
                                "event=INTERNAL_SERVER_ERROR method={} path={}",
                                request.getMethod(),
                                request.getRequestURI(),
                                ex);

                ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);

                problem.setTitle("Internal Server Error");
                problem.setDetail("An unexpected error occurred.");

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
        }

        @ExceptionHandler(ParticipationNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleParticipationNotFound(ParticipationNotFoundException ex,
                        WebRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(buildProblem(HttpStatus.NOT_FOUND, "Participation Not Found", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(CampaignNotAvailableException.class)
        public ResponseEntity<ProblemDetail> handleCampaignNotAvailable(
                        CampaignNotAvailableException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(buildProblem(HttpStatus.NOT_FOUND, "Campaign Not Available", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(PublisherNotActiveException.class)
        public ResponseEntity<ProblemDetail> handlePublisherNotActive(
                        PublisherNotActiveException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(buildProblem(HttpStatus.FORBIDDEN, "Publisher Not Active", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(ParticipationAlreadyExistsException.class)
        public ResponseEntity<ProblemDetail> handleParticipationAlreadyExists(
                        ParticipationAlreadyExistsException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(buildProblem(HttpStatus.CONFLICT, "Participation Already Exists", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(AffiliateLinkNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleAffiliateLinkNotFound(
                        AffiliateLinkNotFoundException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(buildProblem(HttpStatus.NOT_FOUND, "Affiliate Link Not Found", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(IncompatibleConversionException.class)
        public ProblemDetail handleIncompatibleConversion(
                        IncompatibleConversionException ex) {

                return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        }

        @ExceptionHandler(CampaignBudgetNotFoundException.class)
        public ProblemDetail handleIncompatibleConversion(CampaignBudgetNotFoundException ex) {

                return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        }

        @ExceptionHandler(CommissionNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleCommissionNotFound(
                        CommissionNotFoundException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                                buildProblem(HttpStatus.NOT_FOUND, "Commission Not Found", ex.getMessage(), request));
        }

        @ExceptionHandler(CampaignNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleCampaignNotFound(
                        CampaignNotFoundException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                                buildProblem(HttpStatus.NOT_FOUND, "Campaign Not Found", ex.getMessage(), request));
        }

        @ExceptionHandler(UnauthorizedCampaignAccessException.class)
        public ResponseEntity<ProblemDetail> handleUnauthorizedCampaignAccess(
                        UnauthorizedCampaignAccessException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(buildProblem(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request));
        }

        @ExceptionHandler(CommissionAlreadyProcessedException.class)
        public ResponseEntity<ProblemDetail> handleCommissionAlreadyProcessed(
                        CommissionAlreadyProcessedException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.CONFLICT).body(buildProblem(HttpStatus.CONFLICT,
                                "Commission Already Processed", ex.getMessage(), request));
        }

        @ExceptionHandler(InvalidRejectionReasonException.class)
        public ResponseEntity<ProblemDetail> handleInvalidRejectionReason(
                        InvalidRejectionReasonException ex, WebRequest request) {

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildProblem(HttpStatus.BAD_REQUEST,
                                "Invalid Rejection Reason", ex.getMessage(), request));
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ProblemDetail> handleIllegalStateException(
                        IllegalStateException ex, WebRequest request) {

                log.error(
                                "event=INTERNAL_SERVER_ERROR reason=ILLEGAL_STATE",
                                ex);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(buildProblem(HttpStatus.INTERNAL_SERVER_ERROR, "Illegal State", ex.getMessage(),
                                                request));
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ProblemDetail> handleResponseStatusException(
                        ResponseStatusException ex) {
                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                ex.getStatusCode(),
                                ex.getReason() != null ? ex.getReason() : "Request failed");

                problem.setTitle("Request Error");

                return ResponseEntity
                                .status(ex.getStatusCode())
                                .body(problem);
        }

        @ExceptionHandler(PostbackRateLimitException.class)
        public ResponseEntity<ProblemDetail> handlePostbackRateLimit(
                        PostbackRateLimitException ex) {
                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.TOO_MANY_REQUESTS,
                                ex.getMessage());

                problem.setTitle("Too Many Requests");

                return ResponseEntity
                                .status(HttpStatus.TOO_MANY_REQUESTS)
                                .header(
                                                HttpHeaders.RETRY_AFTER,
                                                String.valueOf(ex.getRetryAfterSeconds()))
                                .body(problem);
        }

        // @ExceptionHandler(MethodArgumentNotValidException.class)
        // public ResponseEntity<Map<String, Object>>
        // handleValidation(MethodArgumentNotValidException ex) {
        // Map<String, String> errors = new LinkedHashMap<>();
        // ex.getBindingResult().getFieldErrors()
        // .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        // return ResponseEntity.badRequest().body(Map.of("status", 400, "errors",
        // errors));
        // }

        // @ExceptionHandler({ MissingServletRequestParameterException.class,
        // HttpMessageNotReadableException.class })
        // public ResponseEntity<Map<String, Object>> handleBadRequest(Exception ex) {
        // return ResponseEntity.badRequest().body(Map.of("status", 400, "message",
        // ex.getMessage()));
        // }

        @ExceptionHandler(MissingServletRequestParameterException.class)
        public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException ex) {
                return ResponseEntity.badRequest().body(Map.of(
                                "status", 400,
                                "message", "Missing required parameter: " + ex.getParameterName()));
        }

        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
                return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                                .body(Map.of("status", 405, "message", ex.getMessage()));
        }

        @ExceptionHandler(NoResourceFoundException.class)
        public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of("status", 404, "message", ex.getMessage()));
        }

}
