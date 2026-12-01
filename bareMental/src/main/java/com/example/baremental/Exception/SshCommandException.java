package com.example.baremental.Exception;

// 自定义异常类
    public  class SshCommandException extends RuntimeException {
        private final String output;

        public SshCommandException(String message, String output) {
            super(message);
            this.output = output;
        }
    }
