package com.udacity.jwdnd.course1.cloudstorage.service;
import com.udacity.jwdnd.course1.cloudstorage.mapper.CredentialMapper;
import org.springframework.stereotype.Service;
import com.udacity.jwdnd.course1.cloudstorage.model.*;


import java.security.SecureRandom;
import java.util.Base64;
import java.util.ArrayList;
@Service
public class CredentialService {
    private final CredentialMapper credentialMapper;
    private final EncryptionService encryptionService;
    private UserService userService;

    public CredentialService(CredentialMapper credentialMapper, UserService userService, EncryptionService encryptionService) {
        this.credentialMapper = credentialMapper;
        this.userService = userService;
        this.encryptionService = encryptionService;
    }

    public ArrayList<Credential> getCredentialsByUserId(Integer userid) {
        ArrayList<Credential> credentials = credentialMapper.getCredsByUserId(userid);
        for (Credential credential : credentials) {
            String decryptedPassword = encryptionService.decryptValue(credential.getPassword(), credential.getKey());
            credential.setDecryptedPassword(decryptedPassword);
        }
        return credentials;
    }

    public int uploadCredential(Credential credential,Integer currUserID) {
        SecureRandom random = new SecureRandom();
        byte[] key = new byte[16];
        random.nextBytes(key);
        String encodedKey = Base64.getEncoder().encodeToString(key);
        String encryptedPassword = encryptionService.encryptValue(credential.getPassword(), encodedKey);
        //source https://knowledge.udacity.com/questions/433666 + https://github.com/ploratran/SuperDuperDrive
        if (credential.getCredentialId() == null) {
            return credentialMapper.insert(new Credential(null, credential.getUrl(), credential.getUsername(), encodedKey, encryptedPassword, currUserID));
            //return noteMapper.insert(new Note(null,"123","123", currUserID));
        } else {
            return credentialMapper.updateCredential(new Credential(credential.getCredentialId(), credential.getUrl(), credential.getUsername(), encodedKey, encryptedPassword, currUserID));
        }
    }
    public int deleteCredential(int credentialId) {
        return credentialMapper.deleteCredentialById(credentialId);
    }


}
