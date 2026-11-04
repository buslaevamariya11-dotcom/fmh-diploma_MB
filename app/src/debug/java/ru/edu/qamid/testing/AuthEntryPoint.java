package ru.edu.qamid.testing;
import dagger.hilt.EntryPoint;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import ru.edu.qamid.auth.AppAuth;
@EntryPoint @InstallIn(SingletonComponent.class)
public interface AuthEntryPoint { AppAuth auth();
 ru.edu.qamid.repository.userRepository.UserRepository users(); }
