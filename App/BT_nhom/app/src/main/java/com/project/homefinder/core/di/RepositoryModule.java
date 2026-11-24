package com.project.homefinder.core.di;

import com.project.homefinder.core.data.repository.AppointmentRepository;
import com.project.homefinder.core.data.repository.AppointmentRepositoryImpl;
import com.project.homefinder.core.data.repository.AuthRepository;
import com.project.homefinder.core.data.repository.AuthRepositoryImpl;
import com.project.homefinder.core.data.repository.MarketRepository;
import com.project.homefinder.core.data.repository.MarketRepositoryImpl;
import com.project.homefinder.core.data.repository.ReportRepository;
import com.project.homefinder.core.data.repository.ReportRepositoryImpl;
import com.project.homefinder.core.data.repository.RoomRepository;
import com.project.homefinder.core.data.repository.RoomRepositoryImpl;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {

    @Binds
    @Singleton
    public abstract AuthRepository bindAuthRepository(AuthRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract RoomRepository bindRoomRepository(RoomRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract AppointmentRepository bindAppointmentRepository(AppointmentRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract MarketRepository bindMarketRepository(MarketRepositoryImpl impl);

    @Binds
    @Singleton
    public abstract ReportRepository bindReportRepository(ReportRepositoryImpl impl);
}
