package com.hotel.managementsystem.service;

import com.hotel.managementsystem.dto.CreateRoomRequest;
import com.hotel.managementsystem.dto.CreateRoomTypeRequest;
import com.hotel.managementsystem.dto.RoomResponse;
import com.hotel.managementsystem.dto.RoomTypeResponse;
import com.hotel.managementsystem.entity.Company;
import com.hotel.managementsystem.entity.Room;
import com.hotel.managementsystem.entity.RoomType;
import com.hotel.managementsystem.entity.roomStatus;
import com.hotel.managementsystem.repository.CompanyRepository;
import com.hotel.managementsystem.repository.RoomRepository;
import com.hotel.managementsystem.repository.RoomTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final CompanyRepository companyRepository;

    public RoomService(RoomRepository roomRepository, RoomTypeRepository roomTypeRepository,
                       CompanyRepository companyRepository) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.companyRepository = companyRepository;
    }

    @PreAuthorize("hasRole('owner')")
    @Transactional
    public RoomTypeResponse createRoomType(CreateRoomTypeRequest request, UUID companyId) {
        RoomType roomType = new RoomType();
        roomType.setCompanyId(companyRepository.getReferenceById(companyId));
        roomType.setName(request.name());
        roomType.setDescription(request.description());
        roomType.setMaxguests(String.valueOf(request.maxGuests()));
        return RoomTypeResponse.from(roomTypeRepository.save(roomType));
    }

    /** Locks the hotel, so two requests can't both add the same room number. */
    @PreAuthorize("hasRole('owner')")
    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request, UUID companyId) {
        Company company = companyRepository.findByIdForUpdate(companyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!roomTypeRepository.existsByIdAndCompanyId_Id(request.roomTypeId(), companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room type not found");
        }
        if (roomRepository.findByHotelCompanyId_IdAndRoomNo(companyId, request.roomNo()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room " + request.roomNo() + " already exists");
        }
        Room room = new Room();
        room.setHotelCompanyId(company);
        room.setRoomTypeId(roomTypeRepository.getReferenceById(request.roomTypeId()));
        room.setRoomNo(request.roomNo());
        room.setFloorNo(request.floorNo());
        room.setNotes(request.notes());
        room.setRoomStatus(roomStatus.Available);
        return RoomResponse.from(roomRepository.save(room));
    }

    public List<RoomTypeResponse> listRoomTypes(UUID companyId) {
        return roomTypeRepository.findByCompanyId_IdOrderByName(companyId).stream().map(RoomTypeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> listRooms(roomStatus status, UUID companyId) {
        List<Room> rooms = status == null
                ? roomRepository.findByHotelCompanyId_IdOrderByRoomNo(companyId)
                : roomRepository.findByHotelCompanyId_IdAndRoomStatusOrderByRoomNo(companyId, status);
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(UUID roomId, UUID companyId) {
        return roomRepository.findById(roomId)
                .filter(r -> r.getHotelCompanyId().getId().equals(companyId))
                .map(RoomResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    /** Rooms of this type with no booking in the way. createBooking still checks again under a lock. */
    @Transactional(readOnly = true)
    public List<RoomResponse> freeRooms(UUID roomTypeId, Instant checkIn, Instant checkOut, UUID companyId) {
        if (!checkOut.isAfter(checkIn)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check-out must be after check-in");
        }
        return roomRepository.findFreeRooms(companyId, roomTypeId, checkIn, checkOut).stream()
                .map(RoomResponse::from).toList();
    }

    /** Check-out leaves a room Dirty, and check-in refuses it until this is called. */
    @PreAuthorize("hasAnyRole('housekeeping', 'receptionist')")
    @Transactional
    public RoomResponse markClean(UUID roomId, UUID companyId) {
        Room room = roomRepository.findByIdForUpdate(roomId)
                .filter(r -> r.getHotelCompanyId().getId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
        if (room.getRoomStatus() != roomStatus.Dirty) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room is " + room.getRoomStatus());
        }
        room.setRoomStatus(roomStatus.Available);
        return RoomResponse.from(room);
    }
}
