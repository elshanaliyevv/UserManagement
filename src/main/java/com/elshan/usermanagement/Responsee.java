package com.elshan.usermanagement;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class Responsee{
    public String sucseedMessage() {
        return "Qeydiyyat ugurludur";
    }
    public String passwordMessage() {
        return "Yalnis parol";
    }
    public String userNotFound(){
        return "Istifadeci tapilmadi";
    }
}
