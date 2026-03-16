// 正则表达式定义
const regs = {
  email: /^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/,
  number: /^\+?[1-9][0-9]*$/,
  password: /^(?=.*\d)(?=.*[a-zA-Z])[a-zA-Z0-9~!@#$%^&*_]{8,}$/,
  version: /^[0-9\.]+$/
}

// 验证函数
const verfiy = (rule, value, reg, callback) => {
  if (value) {
    if (reg.test(value)) {
      callback();
    } else {
      callback(new Error(rule.message))
    }
  } else {
    callback();
  }
}

// 密码检查函数
const checkPassword = (value) => {
  return regs.password.test(value);
}

// 邮箱检查函数
const checkEmail = (value) => {
  return regs.email.test(value);
}

// 密码验证函数
const password = (rule, value, callback) => {
  return verfiy(rule, value, regs.password, callback);
}

// 数字验证函数
const number = (rule, value, callback) => {
  return verfiy(rule, value, regs.number, callback);
}

// 导出所有函数
export default {
  checkPassword,
  checkEmail,
  password,
  number
}