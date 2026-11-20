package com.project.homefinder.feature.landlord.rooms;

import com.project.homefinder.core.data.model.Room;

public class LandlordRoomListItem {
    public static final int TYPE_BUILDING_HEADER = 0;
    public static final int TYPE_ROOM_ITEM = 1;

    private int type;
    private String buildingName;
    private String buildingAddress;
    private int totalRooms;
    private int availableRooms;
    private int rentedRooms;
    private Room room;
    private Room firstRoomInBuilding;

    public static LandlordRoomListItem createHeader(String name, String address, int total, int avail, int rented, Room representativeRoom) {
        LandlordRoomListItem item = new LandlordRoomListItem();
        item.type = TYPE_BUILDING_HEADER;
        item.buildingName = name;
        item.buildingAddress = address;
        item.totalRooms = total;
        item.availableRooms = avail;
        item.rentedRooms = rented;
        item.firstRoomInBuilding = representativeRoom;
        return item;
    }

    public static LandlordRoomListItem createRoom(Room room) {
        LandlordRoomListItem item = new LandlordRoomListItem();
        item.type = TYPE_ROOM_ITEM;
        item.room = room;
        return item;
    }

    public int getType() {
        return type;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getBuildingAddress() {
        return buildingAddress;
    }

    public int getTotalRooms() {
        return totalRooms;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public int getRentedRooms() {
        return rentedRooms;
    }

    public Room getRoom() {
        return room;
    }

    public Room getFirstRoomInBuilding() {
        return firstRoomInBuilding;
    }
}

