package com.master.saas.seed;

import com.master.saas.entity.security.Permission;
import com.master.saas.entity.security.Role;
import com.master.saas.entity.security.User;
import com.master.saas.repository.PermissionRepository;
import com.master.saas.repository.RoleRepository;
import com.master.saas.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${adm.fir.pas}")
    private String firstAdminPassword;
    @Value("${adm.fir.em}")
    private String firstAdminEmail;
    @Value("${adm.fir.usr}")
    private String firstAdminUserName;
    private final Logger logger = LoggerFactory.getLogger(DataSeeder.class);
    public DataSeeder(RoleRepository roleRepository, PermissionRepository permissionRepository,
                      UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        // --- Permissions ---
        if (permissionRepository.count() == 0) {
            Permission userRead = permissionRepository.save(new Permission("USER_READ"));
            Permission userCreate = permissionRepository.save(new Permission("USER_CREATE"));
            Permission userUpdate = permissionRepository.save(new Permission("USER_UPDATE"));
            Permission userDelete = permissionRepository.save(new Permission("USER_DELETE"));
            //Date Entry
            Permission dataEntryRead = permissionRepository.save(new Permission("DATA_READ"));
            Permission dataEntryCreate = permissionRepository.save(new Permission("DATA_CREATE"));
            Permission dataEntryUpdate = permissionRepository.save(new Permission("DATA_UPDATE"));
            Permission dataEntryDelete = permissionRepository.save(new Permission("DATA_DELETE"));
            logger.info("Permissions seeded");
        }

        // --- Roles ---
        if (roleRepository.count() == 0) {
            Permission userRead = permissionRepository.findByName("USER_READ").get();
            Permission userCreate = permissionRepository.findByName("USER_CREATE").get();
            Permission userUpdate = permissionRepository.findByName("USER_UPDATE").get();
            Permission userDelete = permissionRepository.findByName("USER_DELETE").get();
            //Date Entry
            Permission dataEntryRead = permissionRepository.findByName("DATA_READ").get();
            Permission dataEntryCreate = permissionRepository.findByName("DATA_CREATE").get();
            Permission dataEntryUpdate = permissionRepository.findByName("DATA_UPDATE").get();
            Permission dataEntryDelete = permissionRepository.findByName("DATA_DELETE").get();

            // Admin role with all permissions
            Role admin = new Role("ROLE_ADMIN");
            admin.setDescription("Administrator with full access");
            Set<Permission> adminPerms = new HashSet<>();
            adminPerms.add(userRead);
            adminPerms.add(userCreate);
            adminPerms.add(userUpdate);
            adminPerms.add(userDelete);
            admin.setPermissions(adminPerms);
            roleRepository.save(admin);

            // User role with read-only permission
            Role user = new Role("ROLE_USER");
            user.setDescription("Regular user with limited access");
            Set<Permission> userPerms = new HashSet<>();
            userPerms.add(userRead);
            user.setPermissions(userPerms);
            roleRepository.save(user);

            // User role with read-only permission
            Role dataEntry = new Role("ROLE_DATAENTRY");
            dataEntry.setDescription("Data Entry user with limited access");
            Set<Permission> dataEntryPerms = new HashSet<>();
            dataEntryPerms.add(userRead);
            dataEntry.setPermissions(userPerms);
            roleRepository.save(dataEntry);

            logger.info("Roles seeded");
        }

        // --- Default Admin User ---
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();
            User admin = new User(firstAdminUserName, firstAdminEmail, passwordEncoder.encode(firstAdminPassword));
            admin.setFirstName("DefaultAdminFirstName");
            admin.setLastName("DefaultAdminLastName");
            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);
            userRepository.save(admin);

            logger.info("Default admin user created: username=admin, password=[default First Time Pass For First Admin]");
        }
    }
}