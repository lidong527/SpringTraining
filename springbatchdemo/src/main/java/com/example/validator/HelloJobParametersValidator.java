package com.example.validator;

import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;

public class HelloJobParametersValidator implements JobParametersValidator {

    @Override
    public void validate(JobParameters parameters)
            throws InvalidJobParametersException {
        // パラメータ1の値チェック
        String param1 = parameters.getString("param1");
        if (!param1.equals("DEV") &&
                !param1.equals("TEST") &&
                !param1.equals("PROD")) {
            throw new InvalidJobParametersException("param1:" + param1
                    + "DEV/TEST/PRODのいずれかを指定してください");
        }
        // パラメータ2の値チェック
        String param2 = parameters.getString("param2");
        // 数値であることをチェック
        try {
            Integer.parseInt(param2);
        } catch (Exception e) {
            throw new InvalidJobParametersException("param2=" + param2
                    + "paramsは数値を指定してください。");
        }
    }

    /*@Override
    public void validate(JobParameters parameters) throws JobParametersInvalidException {

        if (parameters.getString("name") == null) {
            throw new JobParametersInvalidException("name parameter is required");
        }
    }*/
}

