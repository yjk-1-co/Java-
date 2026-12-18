================================================================
                  旅馆客房管理系统  说明文件（README）
================================================================

一、系统简介
----------------------------------------------------------------
本系统为旅馆客房管理系统，覆盖 数据库（MySQL 8）→ 后端（Spring Boot 3）
→ 前端（Vue 3 + Element Plus）三层，主要业务包括房型/房间/床位管理、
旅客登记、办理入住、退房结算、账单收款与入住率/收入统计。

业务规则：
  1. 房间号全局唯一，床号在房间内唯一；新增房间时按房型床位数自动生成床位。
  2. 空房间可分配给任意性别旅客；非空房间只能续住同性别旅客，禁止混住。
  3. 分配床位校验：床位空闲、房间可用、房间未住满、旅客未在住。
  4. 退房居住天数 = GREATEST(DATEDIFF(退房日期, 入住日期), 1)，住一晚算一天、
     不足一天按一天；金额按夜累计。
  5. 动态定价：房型可设“节假日价”，节假日日历中的日期自动套用节假日价，
     其余日期自动按平日价，无需改价操作；两个单价在入住时快照，事后调价
     不影响在住订单。
     金额 = 平日夜数 × 平日价 + 节假日夜数 × 节假日价。
  6. 退房后释放床位；房间无人则恢复空房并清除性别限制，同时自动生成账单。

房型与每日住宿费（节假日价默认未设置，可在“房型管理”里自行填写）：
  朝南两人间  2 床  180 元/天
  朝南三人间  3 床  240 元/天
  朝北三人间  3 床  210 元/天
  朝北四人间  4 床  280 元/天

二、技术栈
----------------------------------------------------------------
  后端：JDK 17+、Spring Boot 3.5、Spring Web、Validation、
        MyBatis-Plus 3.5.9、MySQL 8、Lombok、Springdoc OpenAPI 3、
        JWT(jjwt)、BCrypt
  前端：Vue 3、TypeScript、Vite 5、Element Plus、Vue Router、
        Pinia、Axios、ECharts、dayjs
  数据库：MySQL 8.0、utf8mb4、InnoDB、DECIMAL(10,2)、DATE/DATETIME

三、运行环境
----------------------------------------------------------------
  1. JDK 17 ~ 21（完整 JDK，勿用精简版 JRE）
  2. Maven 3.8+
  3. Node.js 18+ 与 npm
  4. MySQL 8.0，端口 3306

四、目录结构
----------------------------------------------------------------
hotel-room-management/
├── sql/                      数据库脚本（按编号顺序执行）
│   ├── 01_schema.sql        建库建表（10 张表 + 索引 + 外键）
│   ├── 02_init_data.sql      初始化数据（房型/房间/床位/旅客/入住/账单/账号）
│   ├── 03_queries.sql        常用业务查询 SQL（示例，可跳过）
│   ├── 04_checkin_tx.sql     入住事务 SQL 示例
│   ├── 05_checkout_tx.sql    退房事务 SQL 示例（按夜计价）
│   ├── 06_views.sql          可选视图（4 个）
│   └── 07_holiday_price.sql  节假日定价升级脚本（仅用于已建库升级）
├── backend/                  Spring Boot 后端（Maven 工程）
├── frontend/                 Vue3 前端（Vite 工程）
└── docs/                     界面截图、架构图与录屏讲稿

五、数据库初始化
----------------------------------------------------------------
  1. 安装并启动 MySQL 8.0，确认端口 3306。
  2. 按顺序执行脚本（命令行示例，密码按本机实际输入）：

       mysql -uroot -p < sql/01_schema.sql
       mysql -uroot -p < sql/02_init_data.sql
       mysql -uroot -p < sql/06_views.sql     （可选，创建视图）

     若数据库是按旧版脚本建立的，再执行一次升级脚本（不会丢数据）：
       mysql -uroot -p hotel_room_management < sql/07_holiday_price.sql

     03_queries.sql / 04_checkin_tx.sql / 05_checkout_tx.sql 为示例说明
     脚本，可直接在客户端运行学习，不影响系统启动。
  3. 后端配置文件：backend/src/main/resources/application.yml
     数据库连接：jdbc:mysql://localhost:3306/hotel_room_management
     默认用户名 root，密码 123456；如本机不同，请修改该文件中的
     spring.datasource.username 与 spring.datasource.password。

六、后端启动
----------------------------------------------------------------
       cd backend
       mvn spring-boot:run
     或打包后运行：
       mvn -DskipTests package
       java -jar target/hotel-room-management-1.0.0.jar

  服务地址：http://localhost:8081
  接口文档（Swagger）：http://localhost:8081/swagger-ui.html
  说明：本机 8080 被系统进程占用，服务默认运行在 8081；端口可在
  application.yml 的 server.port 中调整。若本机存在多个 JDK，请确保
  JAVA_HOME 指向完整 JDK 17~21。

七、前端启动
----------------------------------------------------------------
       cd frontend
       npm install
       npm run dev

  开发地址：http://localhost:5173
  后端地址在 frontend/.env.development 中配置：
       VITE_API_BASE_URL=http://localhost:8081/api
  生产构建：npm run build，产物在 frontend/dist 目录。

八、默认登录账号
----------------------------------------------------------------
  用户名 admin        密码 123456    角色 ADMIN（管理员）
  用户名 receptionist 密码 123456   角色 RECEPTIONIST（前台）
  密码以 BCrypt 存储；后端启动时会自动校正 admin 密码为 123456
  （幂等，不影响后续改密）。

九、主要接口
----------------------------------------------------------------
  统一返回格式：{ "code": 200, "message": "success", "data": {} }
  除登录外，所有接口需在请求头携带：Authorization: Bearer <token>

  方法    路径                                  说明
  ------  -----------------------------------  ------------------------
  POST    /api/auth/login                      登录，返回 JWT
  GET     /api/dashboard/stats                 首页统计
  POST/   /api/room-types                     房型 CRUD
  GET/PUT
  DELETE
  GET     /api/room-types/all                  全部启用房型（下拉框）
  POST/   /api/rooms                          房间 CRUD（新增自动生成床位）
  GET/PUT
  DELETE
  GET     /api/rooms/{id}/beds                 某房间床位状态
  GET     /api/beds                           床位分页查询
  POST/   /api/guests                         旅客登记 / 查询 / 修改
  GET/PUT
  GET     /api/guests/{id}                     旅客详情
  POST    /api/check-ins                      办理入住（指定床位或自动推荐）
  GET     /api/check-ins                      入住记录分页
  GET     /api/check-ins/available-beds       可用床位（按性别/朝向/房型）
  POST    /api/check-ins/{id}/check-out       办理退房（结算并生成账单）
  GET     /api/bills                          账单分页
  GET     /api/bills/{id}                      账单详情
  POST    /api/bills/{id}/pay                  账单支付
  GET     /api/stats/occupancy                入住率统计（按房型/性别）
  GET     /api/stats/income                    每日收入趋势

十、并发控制要点
----------------------------------------------------------------
  @Transactional         入住/退房全程事务，异常整体回滚
  SELECT ... FOR UPDATE  锁定床位行、房间行、入住记录行，串行化并发操作
  uk_active_bed_id       唯一索引兜底：同一床位同时只能有一条在住记录
  uk_active_guest_id    唯一索引兜底：同一旅客同时只能有一条在住记录
  room.version 乐观锁    房间状态更新带版本校验，防止更新覆盖
  全局异常处理           DuplicateKeyException 转为友好提示
                         “床位/旅客被并发占用”

十一、常见问题
----------------------------------------------------------------
  1. 后端启动报 javax.naming.NamingException：JAVA_HOME 指向了精简版
     JDK，请切换到完整 JDK 17~21。
  2. Lombok 报错找不到 getter：JDK 24/25 需 Lombok 1.18.40+，
     推荐使用 JDK 17~21 编译运行。
  3. 登录失败：确认已执行 01_schema.sql、02_init_data.sql，且
     application.yml 中数据库账号密码正确。
  4. 前端请求 401：登录过期或未携带 token，重新登录即可；确认后端
     已启动且 VITE_API_BASE_URL 正确。
  5. 删除房型/房间失败：业务规则要求房型未被房间引用、房间无历史
     入住记录，请先清理关联数据。
