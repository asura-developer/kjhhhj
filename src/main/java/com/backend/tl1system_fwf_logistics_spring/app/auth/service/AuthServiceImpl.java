package com.backend.tl1system_fwf_logistics_spring.app.auth.service;

import com.backend.tl1system_fwf_logistics_spring.app.auth.model.ChangePasswordDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.LoginDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.model.ReLoginDto;
import com.backend.tl1system_fwf_logistics_spring.app.auth.repository.AuthDao;
import com.backend.tl1system_fwf_logistics_spring.app.authDevice.repository.AuthDeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.device.model.Device;
import com.backend.tl1system_fwf_logistics_spring.app.device.repository.DeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.model.UserAuth;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuth.repository.UserAuthRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.model.UserAuthDevice;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthDevice.repository.UserAuthDeviceRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.model.UserAuthLogin;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository.UserAuthLoginDao;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLogin.repository.UserAuthLoginRepository;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model.UserAuthLoginHistory;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.repository.UserAuthLoginHistoryRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@ExtensionMethod({Extension.class})
public class AuthServiceImpl implements AuthService {

    private final AppUtil appUtil;
    private final PasswordEncoder passwordEncoder;
    private final DaoAuthenticationProvider daoAuthenticationProvider;
    private final JwtAuthenticationProvider jwtAuthenticationProvider;
    private final UserAuthRepository userAuthRepository;
    private final AuthDeviceRepository authDeviceRepository;
    private final UserAuthDeviceRepository userAuthDeviceRepository;
    private final UserAuthLoginRepository userAuthLoginRepository;
    private final UserAuthLoginHistoryRepository userAuthLoginHistoryRepository;
    private final UserAuthLoginDao userAuthLoginDao;
    private final UserAuthDao userAuthDao;
    private final DeviceRepository deviceRepository;
    private final MsgLocaleUtil msgLocaleUtil;

    private final AuthDao authDao;
    private final UserAuthDao userDao;

    private final JwtEncoder accessTokenJwtEncoder;
    private JwtEncoder refreshTokenJwtEncoder;

    @Autowired
    @Qualifier("refreshTokenJwtEncoder")
    public void setRefreshTokenJwtEncoder(JwtEncoder refreshTokenJwtEncoder) {
        this.refreshTokenJwtEncoder = refreshTokenJwtEncoder;
    }

    @Override
    @Transactional
    public Map<String, Object> login(Headers headers, LoginDto loginDto) {

        Authentication auth = new UsernamePasswordAuthenticationToken(loginDto.username(), loginDto.password());

        auth = daoAuthenticationProvider.authenticate(auth);

        String scope = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> !authority.contains("ROLE_"))
                .collect(Collectors.joining(" "));

        return authTokenBuilder(headers, auth, scope, loginDto.latitude(), loginDto.longitude());

    }

    @Override
    @Transactional
    public Map<String, Object> reLogin(Headers headers, ReLoginDto reLoginDto) {

        BearerTokenAuthenticationToken token = new BearerTokenAuthenticationToken(reLoginDto.refreshToken());

        Authentication auth = jwtAuthenticationProvider.authenticate(token);

        Jwt jwt = (Jwt) auth.getCredentials();

        return authTokenBuilder(headers, auth, jwt.getClaimAsString("scope"), null, null);
    }

    @Transactional
    @Override
    public void logout(Headers headers) {

        userAuthLoginRepository.permanentDeleteByAuthToken(appUtil.generateHmacSHA256Hex(headers.getAccessToken()));
        userAuthLoginHistoryRepository.logOutByAuthToken(appUtil.generateHmacSHA256Hex(headers.getAccessToken()), headers.getOperatedBy().getUserAuthId());

    }
    @Override
    public Map<String, Object> getProfile(Headers headers) {

        return userAuthDao.getDetailByUserAuthId(headers, headers.getOperatedBy().getUserAuthId());
    }

    @Override
    @Transactional
    public Map<String, Object> changePasswordKeepLogin(Headers headers, ChangePasswordDto changePasswordDto) {

        BearerTokenAuthenticationToken token = new BearerTokenAuthenticationToken(changePasswordDto.refreshToken());

        Authentication auth = jwtAuthenticationProvider.authenticate(token);
        Jwt jwt = (Jwt) auth.getCredentials();

        return authTokenBuilder(headers, auth, jwt.getClaimAsString("scope"), changePasswordDto.latitude(), changePasswordDto.longitude());
    }

    @Transactional
    @Override
    public void changePassword(Headers headers, ChangePasswordDto changePasswordDto, UserAuth userAuth) {

        // 3. Change Password
        userAuth.setPassword(passwordEncoder.encode(changePasswordDto.newPassword().strAccept(250)));
        userAuth.setSecretPassword(changePasswordDto.newPassword().strAccept(250));
        userAuth.setForceChangePassword(0);
        userAuth.setLastChangePasswordAt(LocalDateTime.now());

        if (userAuth.getPasswordExpireInSecond() != null && userAuth.getPasswordExpireInSecond() > 0) {
            userAuth.setPasswordExpireAt(LocalDateTime.now().plusSeconds(userAuth.getPasswordExpireInSecond()));
        }
        else {
            userAuth.setPasswordExpireAt(null);
        }

        userAuthRepository.save(userAuth);

        // 4. Check terminate token
        if (changePasswordDto.terminateTokenStatus() == 1) {
            userAuthLoginRepository.permanentDeleteByUserAuthId(userAuth.getUserAuthId());
            userAuthLoginHistoryRepository.deleteByUserAuthId(userAuth.getUserAuthId(), headers.getOperatedBy().getUserAuthId());
        }
    }

    private Map<String, Object> authTokenBuilder(Headers headers, Authentication auth, String scope, Double latitude, Double longitude) {

        Instant now = Instant.now();

        int numExpire = 600000 - 1; // Default add 1 minute more
        String ttlType = "Minutes";
        JwtClaimsSet accessTokenJwtClaimsSet = JwtClaimsSet.builder()
                .issuedAt(now)
                .issuer("client")
                .expiresAt(now.plus(numExpire, ChronoUnit.MINUTES)) // Variant: 60 seconds
                .subject(auth.getName())
                .claim("scope", scope)
                .build();

        JwtClaimsSet refreshTokenJwtClaimsSet = JwtClaimsSet.builder()
                .issuedAt(now)
                .issuer("client")
                .expiresAt(now.plus(numExpire + 60, ChronoUnit.MINUTES)) // Variant: 60 seconds
                .subject(auth.getName())
                .claim("scope", scope)
                .build();

        String accessToken = accessTokenJwtEncoder.encode(
                JwtEncoderParameters.from(accessTokenJwtClaimsSet)
        ).getTokenValue();

        String refreshToken = refreshTokenJwtEncoder.encode(
                JwtEncoderParameters.from(refreshTokenJwtClaimsSet)
        ).getTokenValue();

        Map<String, Object> userProfileMap = userDao.getAuthProfileByUsername(headers, auth.getName(), true);
        UserAuth userAuth = appUtil.mapToModel(userProfileMap, UserAuth.class);
        userAuth.setUserAuthId((UUID) userProfileMap.get("authId"));

        Device device = null;

        if (Strings.isNotBlank(headers.getDeviceToken())) {
            device = deviceRepository.findDeviceByNotificationDeviceToken(headers.getDeviceToken());
        }

        if (device == null) {

            if (Strings.isNotBlank(headers.getDeviceToken())) {
                device = new Device();
                device.setDeviceCode(null);

                device.setCompany(headers.getCompany());
                device.setDeviceTitle(headers.getDeviceName());
                device.setDeviceOsTitle(headers.getDeviceOS());
                device.setDeviceOsVersion(headers.getDeviceVersion());
                device.setDevicePlatform(headers.getDevicePlatform());
                device.setNotificationPlatform(headers.getNotificationPlatform());
                device.setNotificationDeviceToken(headers.getDeviceToken());
                device.setActiveAt(headers.getOperatedAt());
                device.setOperationStatus(1);
                device.setVisibleStatus(1);
                device.setEnableStatus(1);
                device.setDeletedStatus(0);
                deviceRepository.save(device);
            }
        }

        if (auth instanceof UsernamePasswordAuthenticationToken) {

            // REMOVE CURRENT USER LOGIN CURRENT DEVICE
            List<UserAuthDevice> userAuthDevices = userAuthDeviceRepository.findByUserAuthIdAndDeviceId(userAuth.getUserAuthId(), device != null ? device.getDeviceId() : null);

            if (!userAuthDevices.isEmpty()){

                List<UUID> userAuthDeviceIds = new ArrayList<>();
                for (UserAuthDevice userAuthDevice : userAuthDevices){
                    if (userAuthDevice.getDevice() != null && userAuthDevice.getDevice().getNotificationDeviceToken() != null) {
                        userAuthDeviceIds.add(userAuthDevice.getUserAuthDeviceId());
                    }
                }

                userAuthLoginRepository.permanentDeleteByUserAuthDeviceIds(userAuthDeviceIds);
                userAuthLoginHistoryRepository.deleteByUserAuthDeviceIds(userAuthDeviceIds);

            }

            // END REMOVE ALL CURRENT DEVICE USER ACTIVE

            UserAuthDevice userAuthDevice = new UserAuthDevice();
            userAuthDevice.setUserAuth(userAuth);
            userAuthDevice.setDevice(device);
            userAuthDevice.setActiveAt(headers.getOperatedAt());
            userAuthDevice.setOperationStatus(1);
            userAuthDevice.setVisibleStatus(1);
            userAuthDevice.setEnableStatus(1);
            userAuthDevice.setDeletedStatus(0);
            userAuthDeviceRepository.save(userAuthDevice);

            UserAuthLogin userAuthLogin = new UserAuthLogin();
            userAuthLogin.setUserAuth(userAuth);
            userAuthLogin.setUserAuthDevice(userAuthDevice);
            userAuthLogin.setAuthTokenType("Bearer");
            userAuthLogin.setAuthToken(appUtil.generateHmacSHA256Hex(accessToken));
            userAuthLogin.setAuthActiveAt(headers.getOperatedAt());
            userAuthLogin.setLogInAt(headers.getOperatedAt());
            userAuthLogin.setIpAddress(headers.getRequest().getRemoteAddr());
            if (latitude != null && longitude != null) {
                userAuthLogin.setLatitude(latitude);
                userAuthLogin.setLongitude(longitude);
            }
            userAuthLogin.setActiveAt(headers.getOperatedAt());
            userAuthLogin.setOperationStatus(1);
            userAuthLogin.setVisibleStatus(1);
            userAuthLogin.setEnableStatus(1);
            userAuthLogin.setDeletedStatus(0);
            userAuthLoginRepository.save(userAuthLogin);

            UserAuthLoginHistory userAuthLoginHistory = new UserAuthLoginHistory();
            userAuthLoginHistory.setUserAuth(userAuth);
            userAuthLoginHistory.setUserAuthDevice(userAuthDevice);
            userAuthLoginHistory.setAuthTokenType("Bearer");
            userAuthLoginHistory.setAuthToken(appUtil.generateHmacSHA256Hex(accessToken));
            userAuthLoginHistory.setAuthActiveAt(headers.getOperatedAt());
            userAuthLoginHistory.setLogInAt(headers.getOperatedAt());
            userAuthLoginHistory.setIpAddress(headers.getRequest().getRemoteAddr());
            if (latitude != null && longitude != null) {
                userAuthLoginHistory.setLatitude(latitude);
                userAuthLoginHistory.setLongitude(longitude);
            }
            userAuthLoginHistory.setActiveAt(headers.getOperatedAt());
            userAuthLoginHistory.setOperationStatus(1);
            userAuthLoginHistory.setVisibleStatus(1);
            userAuthLoginHistory.setEnableStatus(1);
            userAuthLoginHistory.setDeletedStatus(0);
            userAuthLoginHistoryRepository.save(userAuthLoginHistory);
        }
        else if (auth instanceof JwtAuthenticationToken) {

            UserAuthLogin userAuthLogin = userAuthLoginRepository.findByAuthToken(appUtil.generateHmacSHA256Hex(headers.getAccessToken()));

            UserAuthDevice userAuthDevice = null;

            if (userAuthLogin == null){

                userAuthDevice = new UserAuthDevice();
                userAuthDevice.setUserAuth(userAuth);
                userAuthDevice.setDevice(device);
                userAuthDevice.setActiveAt(headers.getOperatedAt());
                userAuthDevice.setOperationStatus(1);
                userAuthDevice.setVisibleStatus(1);
                userAuthDevice.setEnableStatus(1);
                userAuthDevice.setDeletedStatus(0);
                userAuthDeviceRepository.save(userAuthDevice);

                userAuthLogin = new UserAuthLogin();

                userAuthLogin.setUserAuthDevice(userAuthDevice);
                userAuthLogin.setActiveAt(headers.getOperatedAt());
                userAuthLogin.setOperationStatus(1);
                userAuthLogin.setVisibleStatus(1);
                userAuthLogin.setEnableStatus(1);
                userAuthLogin.setDeletedStatus(0);
            }
            else {
                userAuthLogin.setUpdatedAt(headers.getOperatedAt());
                userAuthLogin.setUpdatedBy(headers.getOperatedBy());
            }
            userAuthLogin.setUserAuth(userAuth);
            userAuthLogin.setAuthTokenType("Bearer");
            userAuthLogin.setAuthToken(appUtil.generateHmacSHA256Hex(accessToken));
            userAuthLogin.setAuthActiveAt(headers.getOperatedAt());
            userAuthLogin.setLogInAt(headers.getOperatedAt());
            userAuthLogin.setIpAddress(headers.getRequest().getRemoteAddr());
            if (latitude != null && longitude != null) {
                userAuthLogin.setLatitude(latitude);
                userAuthLogin.setLongitude(longitude);
            }

            userAuthLoginRepository.save(userAuthLogin);

            UserAuthLoginHistory userAuthLoginHistory = userAuthLoginHistoryRepository.findByAuthToken(appUtil.generateHmacSHA256Hex(headers.getAccessToken()));

            if (userAuthLoginHistory == null){

                userAuthLoginHistory = new UserAuthLoginHistory();
                userAuthLoginHistory.setUserAuthDevice(userAuthDevice);
                userAuthLoginHistory.setActiveAt(headers.getOperatedAt());
                userAuthLoginHistory.setOperationStatus(1);
                userAuthLoginHistory.setVisibleStatus(1);
                userAuthLoginHistory.setEnableStatus(1);
                userAuthLoginHistory.setDeletedStatus(0);
            }
            else {
                userAuthLoginHistory.setUpdatedAt(headers.getOperatedAt());
                userAuthLoginHistory.setUpdatedBy(headers.getOperatedBy());
            }
            userAuthLoginHistory.setUserAuth(userAuth);
            userAuthLoginHistory.setAuthTokenType("Bearer");
            userAuthLoginHistory.setAuthToken(appUtil.generateHmacSHA256Hex(accessToken));
            userAuthLoginHistory.setAuthActiveAt(headers.getOperatedAt());
            userAuthLoginHistory.setLogInAt(headers.getOperatedAt());
            userAuthLoginHistory.setIpAddress(headers.getRequest().getRemoteAddr());
            if (latitude != null && longitude != null) {
                userAuthLoginHistory.setLatitude(latitude);
                userAuthLoginHistory.setLongitude(longitude);
            }

            userAuthLoginHistoryRepository.save(userAuthLoginHistory);
        }


        UserAuth usrAuth = userAuthRepository.findByUserAuthId(userAuth.getUserAuthId());
        usrAuth.setLastLoginAt(headers.getOperatedAt());
        userAuthRepository.save(usrAuth);

        // REMOVE PREVIOUS ACCESS TOKEN

        Map<String, Object> authMap = new LinkedHashMap<>();
        authMap.put("tokenType", "Bearer");
        authMap.put("refreshToken", refreshToken);
        authMap.put("accessToken", accessToken);
        authMap.put("ttl", (numExpire + 1));
        authMap.put("ttlType", ttlType);
        authMap.put("auth", userProfileMap);
        return authMap;
    }

    @Override
    public Map<String, Object> getDeviceActiveList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? userAuthLoginDao.recordCountDeviceActiveList(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> deviceActiveList = userAuthLoginDao.selectDeviceActiveList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : deviceActiveList.size()), deviceActiveList);
    }

    @Override
    @Transactional
    public void terminateDevice(Headers headers, List<UUID> userAuthDeviceIds) {

        if (!userAuthDeviceIds.isEmpty()) {
            Integer userAuthDeviceDeleted = userAuthDeviceRepository.deleteByUserAuthDeviceIds(userAuthDeviceIds);

            if (userAuthDeviceDeleted == 1) {
                userAuthLoginRepository.permanentDeleteByUserAuthDeviceIds(userAuthDeviceIds);
                userAuthLoginHistoryRepository.deleteByUserAuthDeviceIds(userAuthDeviceIds, headers.getOperatedBy().getUserAuthId());
            }
        }
    }

    @Override
    public void authenticated(Headers headers) {

        boolean errStatus = false;
        HttpStatusCode errCode = null;
        String errMessage = "";

        String username = null;

        username = headers.getOperatedBy() != null ? headers.getOperatedBy().getUsername() : null;

        UserAuth userAuth = userAuthRepository.findByUsername(username);

        if (userAuth != null) {

            // USER AUTH ACTIVE
            UserAuth userActive = userAuthRepository.findUserAuthActive(username);
            if (!errStatus && userActive == null) {

                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "ACCOUNT_IS_DISABLED");

            }

            // TOKEN VALID
            String authToken = headers.getAccessToken();

            UserAuthLogin userAuthLogin = userAuthLoginRepository.findByAuthToken(appUtil.generateHmacSHA256Hex(authToken));

            if (userAuthLogin == null) {

                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UNAUTHORIZED");
            }

            // CHECK FORCE CHANGE PASSWORD
            if (!errStatus && userActive.getForceChangePassword() == 1) {

                errStatus = true;
                errCode = HttpStatus.UNAUTHORIZED;
                errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "REQUIRED_CHANGE_PASSWORD");

            }

            // CHECK PASSWORD EXPIRE
            if (!errStatus && userActive.getPasswordExpireAt() != null) {

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime passwordExpireAt = userActive.getPasswordExpireAt();

                if (passwordExpireAt.isBefore(now)) {

                    errStatus = true;
                    errCode = HttpStatus.UNAUTHORIZED;
                    errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "PASSWORD_EXPIRED");
                }
            }
        }
        else {
            errStatus = true;
            errCode = HttpStatus.UNAUTHORIZED;
            errMessage = msgLocaleUtil.setMessage(headers.getRequest(), "UNAUTHORIZED");
        }

        if(errStatus){

            throw new ResponseStatusException(errCode, errMessage);
        }
    }
}
