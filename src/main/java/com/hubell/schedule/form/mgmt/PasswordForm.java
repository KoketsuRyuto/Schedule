package com.hubell.schedule.form.mgmt;

import com.hubell.schedule.validator.ComplexPassword;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class PasswordForm {

    @ComplexPassword
    private String password;
}
