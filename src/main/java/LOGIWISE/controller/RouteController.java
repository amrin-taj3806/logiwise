
package LOGIWISE.controller;

import LOGIWISE.entity.Route;
import LOGIWISE.repository.RouteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/routes")
@CrossOrigin(origins = "*")
public class RouteController {

    private final RouteRepository routeRepository;

    public RouteController(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @GetMapping
    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Route> getRoute(@PathVariable Long id) {
        return routeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRoute(@RequestBody Route route) {

        String error = validate(route);

        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        calculateCost(route);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(routeRepository.save(route));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoute(
            @PathVariable Long id,
            @RequestBody Route updated) {

        return routeRepository.findById(id)
                .map(existing -> {

                    String error = validate(updated);

                    if (error != null) {
                        return ResponseEntity.badRequest()
                                .body((Object) error);
                    }

                    existing.setRouteName(updated.getRouteName());
                    existing.setOrigin(updated.getOrigin());
                    existing.setDestination(updated.getDestination());
                    existing.setDistanceKm(updated.getDistanceKm());
                    existing.setVehicleType(updated.getVehicleType());
                    existing.setFuelCost(updated.getFuelCost());
                    existing.setTollCost(updated.getTollCost());
                    existing.setOtherCost(updated.getOtherCost());
                    existing.setEstimatedCost(updated.getEstimatedCost());
                    existing.setActualCost(updated.getActualCost());
                    existing.setRouteStatus(updated.getRouteStatus());

                    calculateCost(existing);

                    return ResponseEntity.ok(
                            (Object) routeRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long id) {

        if (!routeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        routeRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private void calculateCost(Route route) {

        BigDecimal fuel = route.getFuelCost() == null
                ? BigDecimal.ZERO : route.getFuelCost();

        BigDecimal toll = route.getTollCost() == null
                ? BigDecimal.ZERO : route.getTollCost();

        BigDecimal other = route.getOtherCost() == null
                ? BigDecimal.ZERO : route.getOtherCost();

        route.setActualCost(fuel.add(toll).add(other));
    }

    private String validate(Route route) {

        if (route.getRouteName() == null
                || route.getRouteName().isBlank())
            return "Route name is required.";

        if (route.getOrigin() == null || route.getOrigin().isBlank())
            return "Origin is required.";

        if (route.getDestination() == null
                || route.getDestination().isBlank())
            return "Destination is required.";

        if (route.getDistanceKm() <= 0)
            return "Distance must be greater than zero.";

        if (route.getFuelCost() != null
                && route.getFuelCost().compareTo(BigDecimal.ZERO) < 0)
            return "Fuel cost cannot be negative.";

        if (route.getTollCost() != null
                && route.getTollCost().compareTo(BigDecimal.ZERO) < 0)
            return "Toll cost cannot be negative.";

        if (route.getOtherCost() != null
                && route.getOtherCost().compareTo(BigDecimal.ZERO) < 0)
            return "Other cost cannot be negative.";

        return null;
    }
}
