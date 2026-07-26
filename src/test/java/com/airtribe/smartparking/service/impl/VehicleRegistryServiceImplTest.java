package com.airtribe.smartparking.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.airtribe.smartparking.model.Vehicle;
import com.airtribe.smartparking.model.VehicleType;
import com.airtribe.smartparking.repository.VehicleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleRegistryServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleRegistryServiceImpl vehicleRegistryService;

    @Test
    void findOrCreateUpdatesVehicleTypeWhenVehicleAlreadyExists() {
        Vehicle existingVehicle = new Vehicle("KA01AA1234", VehicleType.MOTORCYCLE);
        when(vehicleRepository.findByRegistrationNumber("KA01AA1234")).thenReturn(Optional.of(existingVehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicle savedVehicle = vehicleRegistryService.findOrCreate("KA01AA1234", VehicleType.CAR);

        assertThat(savedVehicle).isSameAs(existingVehicle);
        assertThat(savedVehicle.getVehicleType()).isEqualTo(VehicleType.CAR);
    }

    @Test
    void findOrCreateCreatesVehicleWhenRegistrationIsMissing() {
        when(vehicleRepository.findByRegistrationNumber("KA01AA9999")).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicle savedVehicle = vehicleRegistryService.findOrCreate("KA01AA9999", VehicleType.BUS);

        ArgumentCaptor<Vehicle> captor = ArgumentCaptor.forClass(Vehicle.class);
        verify(vehicleRepository).save(captor.capture());
        assertThat(captor.getValue().getRegistrationNumber()).isEqualTo("KA01AA9999");
        assertThat(captor.getValue().getVehicleType()).isEqualTo(VehicleType.BUS);
        assertThat(savedVehicle.getRegistrationNumber()).isEqualTo("KA01AA9999");
    }
}
