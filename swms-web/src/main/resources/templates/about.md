templates/
├── index.html                 # 系统首页分流页
├── student/
│   ├── login.html             # 学生登录
│   ├── register.html          # 学生注册
│   ├── list.html              # 学生列表（仅管理员/教师可见）
│   ├── add.html
│   ├── edit.html
│   └── myInfo.html            # 学生个人信息页
├── teacher/
│   ├── login.html             # 教师登录
│   ├── register.html          # 教师注册
│   └── list.html              # 教师管理页（仅管理员）
├── admin/
│   ├── login.html             # 管理员登录
│   ├── register.html          # 管理员注册（仅超级管理员开放）
│   └── list.html              # 管理员账号管理
└── noPermission.html          # 无权限提示页