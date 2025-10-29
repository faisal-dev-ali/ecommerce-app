//package com.faisalali.ecommerce.dto;
//
//import io.swagger.v3.oas.annotations.media.Content;
//import io.swagger.v3.oas.annotations.media.ExampleObject;
//import io.swagger.v3.oas.annotations.media.Schema;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//
///**
// * Centralized reusable Swagger examples for consistent API documentation.
// * These constants can be referenced in @ApiResponse annotations across controllers.
// */
//public final class SwaggerExample {
//
//    private SwaggerExample() {
//        // Utility class
//    }
//
//    // ✅ Success Example JSON
//    public static final String SUCCESS_EXAMPLE = """
//        {
//          "status": true,
//          "statusCode": "S001",
//          "message": "Operation successful",
//          "data": {},
//          "timestamp": "2025-10-28T12:30:00"
//        }
//        """;
//
//    // ✅ Validation Error Example JSON
//    public static final String VALIDATION_ERROR_EXAMPLE = """
//        {
//          "status": false,
//          "statusCode": "E001",
//          "message": "Validation failed for one or more fields",
//          "timestamp": "2025-10-28T12:31:00"
//        }
//        """;
//
//    // ✅ Duplicate Error Example JSON
//    public static final String DUPLICATE_ERROR_EXAMPLE = """
//        {
//          "status": false,
//          "statusCode": "E409",
//          "message": "Product with this SKU already exists",
//          "timestamp": "2025-10-28T12:32:00"
//        }
//        """;
//
//    // ✅ Utility methods to use these in controller annotations
//    public static ApiResponse successResponse() {
//        return @ApiResponse(
//                responseCode = "200",
//                description = "Request processed successfully",
//                content = @Content(
//                        mediaType = "application/json",
//                        schema = @Schema(implementation = ServiceResponse.class),
//                        examples = @ExampleObject(
//                                name = "SuccessExample",
//                                value = SUCCESS_EXAMPLE
//                        )
//                )
//        );
//    }
//
//    public static ApiResponse validationErrorResponse() {
//        return @ApiResponse(
//                responseCode = "400",
//                description = "Validation failed",
//                content = @Content(
//                        mediaType = "application/json",
//                        schema = @Schema(implementation = ServiceResponse.class),
//                        examples = @ExampleObject(
//                                name = "ValidationErrorExample",
//                                value = VALIDATION_ERROR_EXAMPLE
//                        )
//                )
//        );
//    }
//
//    public static ApiResponse duplicateErrorResponse() {
//        return @ApiResponse(
//                responseCode = "409",
//                description = "Duplicate SKU or constraint violation",
//                content = @Content(
//                        mediaType = "application/json",
//                        schema = @Schema(implementation = ServiceResponse.class),
//                        examples = @ExampleObject(
//                                name = "DuplicateErrorExample",
//                                value = DUPLICATE_ERROR_EXAMPLE
//                        )
//                )
//        );
//    }
//}
