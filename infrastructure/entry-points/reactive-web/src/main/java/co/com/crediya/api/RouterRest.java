package co.com.crediya.api;

import co.com.crediya.api.dto.CreditAmountResponse;
import co.com.crediya.api.dto.CreditCountResponse;
import co.com.crediya.api.dto.ErrorResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {
    
    @Value("${api.base-path}")
    private String basePath;
    
    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/creditCount",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "getCreditCount",
                    operation = @Operation(
                            operationId = "getCreditCount",
                            summary = "Obtener cantidad total de créditos aprobados",
                            description = "Retorna el número total de créditos que han sido aprobados en el sistema",
                            tags = {"Reportes de Créditos"},
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Cantidad total de créditos obtenida exitosamente",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = CreditCountResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Error al obtener la cantidad de créditos",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ErrorResponseDto.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "500",
                                            description = "Error interno del servidor",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ErrorResponseDto.class)
                                            )
                                    )
                            }
                    )
            ),
            @RouterOperation(
                    path = "/creditAmount",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "getCreditAmount",
                    operation = @Operation(
                            operationId = "getCreditAmount",
                            summary = "Obtener monto total de créditos aprobados",
                            description = "Retorna el monto total de dinero que ha sido prestado en créditos aprobados",
                            tags = {"Reportes de Créditos"},
                            responses = {
                                    @ApiResponse(
                                            responseCode = "200",
                                            description = "Monto total de créditos obtenido exitosamente",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = CreditAmountResponse.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "400",
                                            description = "Error al obtener el monto de créditos",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ErrorResponseDto.class)
                                            )
                                    ),
                                    @ApiResponse(
                                            responseCode = "500",
                                            description = "Error interno del servidor",
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = ErrorResponseDto.class)
                                            )
                                    )
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(GET(basePath + "/creditCount"), handler::getCreditCount)
                .andRoute(GET(basePath + "/creditAmount"), handler::getCreditAmount);
    }
}
