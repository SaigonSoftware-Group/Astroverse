import { ref, computed, reactive } from 'vue';

/**
 * Validation composable for form validation
 * @param {Object} rules - Validation rules object
 * @returns {Object} Validation utilities
 */
export function useValidation(rules = {}) {
  // Reactive state
  const errors = reactive({});
  const touched = reactive({});
  
  // Validation rules
  const validationRules = {
    required: (value, message = 'Trường này là bắt buộc') => {
      if (Array.isArray(value)) return value.length > 0 || message;
      return (value !== null && value !== undefined && value.toString().trim() !== '') || message;
    },
    
    minLength: (min, message) => (value) => {
      if (!value) return true; // Skip if empty (use required for that)
      return value.length >= min || message || `Tối thiểu ${min} ký tự`;
    },
    
    maxLength: (max, message) => (value) => {
      if (!value) return true;
      return value.length <= max || message || `Tối đa ${max} ký tự`;
    },
    
    email: (message = 'Email không hợp lệ') => (value) => {
      if (!value) return true;
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      return emailRegex.test(value) || message;
    },
    
    url: (message = 'URL không hợp lệ') => (value) => {
      if (!value) return true;
      try {
        new URL(value);
        return true;
      } catch {
        return message;
      }
    },
    
    fileType: (allowedTypes, message) => (file) => {
      if (!file) return true;
      const fileType = file.type || '';
      const isAllowed = allowedTypes.some(type => fileType.startsWith(type));
      return isAllowed || message || `Chỉ cho phép file: ${allowedTypes.join(', ')}`;
    },
    
    fileSize: (maxSize, message) => (file) => {
      if (!file) return true;
      return file.size <= maxSize || message || `File không được vượt quá ${formatFileSize(maxSize)}`;
    },
    
    custom: (validator, message) => (value) => {
      try {
        const result = validator(value);
        return result === true || message || 'Giá trị không hợp lệ';
      } catch (error) {
        return message || error.message || 'Lỗi validation';
      }
    }
  };

  // Methods
  const validateField = (field, value) => {
    const fieldRules = rules[field];
    if (!fieldRules) return true;

    // Mark field as touched
    touched[field] = true;

    // Clear previous errors
    delete errors[field];

    // Run validation rules
    for (const rule of fieldRules) {
      let result;
      
      if (typeof rule === 'function') {
        result = rule(value);
      } else if (typeof rule === 'object' && rule.validator) {
        result = rule.validator(value);
      } else {
        continue;
      }

      if (result !== true) {
        errors[field] = result;
        return false;
      }
    }

    return true;
  };

  const validateAll = (data) => {
    let isValid = true;
    
    // Clear all errors
    Object.keys(errors).forEach(key => delete errors[key]);
    
    // Validate all fields
    Object.keys(rules).forEach(field => {
      const fieldValid = validateField(field, data[field]);
      if (!fieldValid) isValid = false;
    });

    return isValid;
  };

  const clearErrors = (field = null) => {
    if (field) {
      delete errors[field];
    } else {
      Object.keys(errors).forEach(key => delete errors[key]);
    }
  };

  const clearTouched = (field = null) => {
    if (field) {
      delete touched[field];
    } else {
      Object.keys(touched).forEach(key => delete touched[key]);
    }
  };

  const reset = () => {
    clearErrors();
    clearTouched();
  };

  // Computed properties
  const hasErrors = computed(() => Object.keys(errors).length > 0);
  
  const isFieldValid = (field) => computed(() => 
    touched[field] && !errors[field]
  );
  
  const isFieldInvalid = (field) => computed(() => 
    touched[field] && !!errors[field]
  );

  const getFieldError = (field) => computed(() => errors[field]);

  const errorList = computed(() => 
    Object.entries(errors).map(([field, error]) => ({ field, error }))
  );

  return {
    // State
    errors: readonly(errors),
    touched: readonly(touched),
    
    // Computed
    hasErrors,
    errorList,
    
    // Methods
    validateField,
    validateAll,
    clearErrors,
    clearTouched,
    reset,
    isFieldValid,
    isFieldInvalid,
    getFieldError,
    
    // Validation rules for easy access
    rules: validationRules
  };
}

// Utility functions
function formatFileSize(bytes) {
  if (bytes === 0) return '0 Bytes';
  
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

function readonly(obj) {
  return computed(() => ({ ...obj }));
}

// Predefined validation rule sets
export const commonRules = {
  novelTitle: [
    (value) => validationRules.required(value, 'Tiêu đề không được để trống'),
    (value) => validationRules.minLength(3, 'Tiêu đề phải có ít nhất 3 ký tự')(value),
    (value) => validationRules.maxLength(200, 'Tiêu đề không được vượt quá 200 ký tự')(value)
  ],
  
  novelDescription: [
    (value) => validationRules.required(value, 'Mô tả không được để trống'),
    (value) => validationRules.minLength(10, 'Mô tả phải có ít nhất 10 ký tự')(value),
    (value) => validationRules.maxLength(1500, 'Mô tả không được vượt quá 1500 ký tự')(value)
  ],
  
  genres: [
    (value) => validationRules.required(value, 'Vui lòng chọn ít nhất một thể loại')
  ],
  
  chapterTitle: [
    (value) => validationRules.required(value, 'Tiêu đề chương không được để trống'),
    (value) => validationRules.minLength(1, 'Tiêu đề chương phải có ít nhất 1 ký tự')(value),
    (value) => validationRules.maxLength(100, 'Tiêu đề chương không được vượt quá 100 ký tự')(value)
  ],
  
  chapterContent: [
    (value) => validationRules.required(value, 'Nội dung chương không được để trống'),
    (value) => validationRules.minLength(50, 'Nội dung chương phải có ít nhất 50 ký tự')(value)
  ],
  
  coverImage: [
    (file) => validationRules.fileType(['image/'], 'Chỉ cho phép file ảnh')(file),
    (file) => validationRules.fileSize(5 * 1024 * 1024, 'Ảnh không được vượt quá 5MB')(file)
  ]
};