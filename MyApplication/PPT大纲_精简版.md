# 电脑配件网上商城 Android应用 - 答辩PPT大纲

## 幻灯片1：封面
- **标题**：电脑配件网上商城移动应用设计与实现
- **副标题**：基于Android平台的电商应用开发
- **信息**：姓名、学号、日期

---

## 幻灯片2：项目概述

### 项目背景
- 移动电商快速发展，电脑配件购买需要便捷的平台
- 用户需求：商品浏览、对比、购买一站式服务

### 项目目标
- 开发功能完整的移动电商应用
- 实现核心购物流程
- 采用Kotlin + Android原生框架

### 技术栈
- **开发语言**：Kotlin 2.0.21
- **平台**：Android SDK 24-36
- **架构**：Fragment架构 + Manager模式
- **UI设计**：Material Design

---

## 幻灯片3：功能需求分析

### 核心功能模块

1. **商品浏览**：首页展示、分类浏览（14个类别）、商品搜索
2. **商品详情**：详细信息、规格参数展示
3. **购物车管理**：添加、修改、删除、选择商品
4. **订单管理**：创建订单、查看订单列表和详情
5. **地址管理**：添加、编辑、删除、设置默认地址
6. **收藏功能**：收藏和取消收藏商品
7. **用户中心**：个人信息、订单、收藏、地址管理入口

### 系统规模
- MVP阶段：支持1000个同时在线用户
- 设计容量：支持10000个同时在线用户

---

## 幻灯片4：用例图（Use Case Diagram）

### 主要参与者
- **用户（Пользователь）**

### 核心用例分组

**1. 商品浏览模块**
- 浏览商品首页
- 搜索商品
- 查看商品详情
- 按分类浏览商品

**2. 购物车管理模块**
- 添加商品到购物车
- 查看购物车
- 修改商品数量
- 删除购物车商品
- 选择购物车商品

**3. 订单管理模块**
- 创建订单
- 查看订单列表
- 查看订单详情

**4. 地址管理模块**
- 添加收货地址
- 编辑收货地址
- 删除收货地址
- 设置默认地址
- 选择收货地址

**5. 收藏管理模块**
- 收藏商品
- 取消收藏商品
- 查看收藏列表

**6. 用户中心模块**
- 查看用户中心
- 管理订单、收藏、地址

### 用例关系
- **包含关系（include）**：创建订单包含选择地址和支付方式
- **扩展关系（extend）**：商品详情可扩展为添加到购物车、收藏等操作

---

## 幻灯片5：序列图 - 创建订单流程（Sequence Diagram）

### 流程参与者
- 用户（Пользователь）
- CartFragment（购物车页面）
- CartManager（购物车管理器）
- CheckoutFragment（结算页面）
- AddressManager（地址管理器）
- OrderManager（订单管理器）
- OrdersFragment（订单列表页面）

### 主要交互流程

1. **从购物车进入结算**
   - 用户点击"结算"按钮
   - CartFragment获取选中商品
   - 导航到CheckoutFragment

2. **地址和支付方式选择**
   - CheckoutFragment加载默认地址（AddressManager）
   - 用户可选择/更改地址
   - 用户选择支付方式

3. **订单创建**
   - 用户点击"支付"按钮
   - CheckoutFragment验证数据
   - 调用OrderManager.createOrder()创建订单
   - OrderManager计算金额、生成订单号
   - 更新订单状态为已支付
   - 从购物车移除商品（CartManager）

4. **跳转到订单列表**
   - 导航到OrdersFragment
   - 显示订单列表

### 关键业务逻辑
- 订单金额计算：小计 = 商品总价，总价 = 小计 + 运费（10.0）
- 订单号生成：ORD + 自增数字
- 数据一致性：创建订单后自动清除购物车对应商品

---

## 幻灯片6：序列图 - 购物车管理流程

### 流程参与者
- 用户（Пользователь）
- ProductDetailFragment（商品详情页）
- CartManager（购物车管理器）
- CartFragment（购物车页面）
- CartAdapter（购物车适配器）

### 主要交互流程

1. **添加商品到购物车**
   - 用户在商品详情页点击"加入购物车"
   - ProductDetailFragment调用CartManager.addItem()
   - CartManager检查商品是否已存在
   - 存在则累加数量，不存在则创建新项
   - 显示成功提示

2. **修改购物车商品**
   - 用户在购物车页面修改数量
   - CartAdapter更新CartItem数量
   - 调用CartManager.updateItem()保存
   - 刷新总价显示

3. **删除购物车商品**
   - 用户点击删除按钮
   - CartAdapter调用CartManager.removeItem()
   - 更新列表显示和总价

### 关键业务逻辑
- 重复添加同一商品：自动累加数量
- 总价计算：仅计算选中商品的总价
- 实时更新：操作后立即更新UI

---

## 幻灯片7：类图（Class Diagram）

### 类图结构说明

**1. 数据模型层（Data Models）**
- `Product`：商品数据类
- `Category`：分类数据类
- `CartItem`：购物车项数据类（包含Product）
- `Order`：订单数据类（包含CartItem列表、Address）
- `Address`：地址数据类
- `OrderStatus`、`PaymentMethod`：枚举类型

**2. 业务逻辑层（Business Logic）**
- `CartManager`（单例）：管理购物车数据
- `OrderManager`（单例）：管理订单数据
- `AddressManager`（单例）：管理地址数据
- `FavoritesManager`（单例）：管理收藏数据

**3. UI层 - Activity**
- `MainActivity`：主活动，管理Fragment导航

**4. UI层 - Fragment（11个）**
- `HomeFragment`、`CategoryFragment`、`CategoryProductsFragment`
- `ProductDetailFragment`、`CartFragment`、`CheckoutFragment`
- `OrdersFragment`、`UserFragment`、`FavoritesFragment`
- `AddressFragment`、`EditAddressFragment`

**5. UI层 - Adapter（6个）**
- `ProductAdapter`、`CartAdapter`、`CategoryAdapter`
- `OrderAdapter`、`AddressAdapter`、`AddressSelectorAdapter`

### 类之间的关系
- **组合关系**：CartItem包含Product，Order包含CartItem列表和Address
- **依赖关系**：Fragment依赖Manager类进行业务处理
- **关联关系**：Adapter关联对应的数据模型类
- **管理关系**：Manager类管理对应的数据模型列表

### 设计模式应用
- **单例模式**：所有Manager类采用单例模式
- **适配器模式**：Adapter类实现RecyclerView.Adapter接口
- **观察者模式**：Fragment观察Manager数据变化

---

## 幻灯片8：核心业务逻辑实现

### 购物车管理（CartManager）

**关键方法：**
```kotlin
fun addItem(product: Product, quantity: Int = 1): Boolean {
    val existingItem = cartItems.find { it.product.id == product.id }
    return if (existingItem != null) {
        existingItem.quantity += quantity  // 累加数量
        true
    } else {
        cartItems.add(CartItem(...))  // 新建项
        true
    }
}

fun getTotalPrice(): Double {
    return cartItems.filter { it.isSelected }
                   .sumOf { it.getTotalPrice() }
}
```

**业务规则：**
- 相同商品自动累加数量
- 总价仅计算选中商品
- 支持商品的增删改查

### 订单管理（OrderManager）

**关键方法：**
```kotlin
fun createOrder(items: List<CartItem>, address: Address, 
                paymentMethod: PaymentMethod): Order {
    val subtotal = items.sumOf { it.getTotalPrice() }
    val shippingFee = 10.0
    val total = subtotal + shippingFee
    val orderNumber = "ORD${nextOrderNumber++}"
    
    return Order(id = nextId++, orderNumber = orderNumber, 
                items = items, address = address, 
                paymentMethod = paymentMethod,
                subtotal = subtotal, total = total, 
                status = OrderStatus.PENDING_PAYMENT)
}
```

**业务规则：**
- 自动计算订单金额
- 生成唯一订单号
- 初始状态为待付款

---

## 幻灯片9：系统实现与测试

### 代码统计
- **总文件数**：26个Kotlin文件
- **核心类**：MainActivity, 11个Fragment, 4个Manager, 6个Adapter
- **代码行数**：约3000+行
- **数据模型**：5个数据类，2个枚举类型

### 测试结果
- **功能测试**：20+测试用例，核心功能全部通过
- **性能测试**：页面加载<2秒，搜索响应<500毫秒
- **兼容性测试**：支持Android 7.0及以上版本
- **界面测试**：符合Material Design规范

### 测试用例示例
- TC-001：首页商品列表展示
- TC-005：添加商品到购物车
- TC-009：创建订单流程
- TC-021：空购物车结算验证

---

## 幻灯片10：总结与展望

### 项目成果
- ✅ 成功实现了完整的购物流程
- ✅ 采用Fragment架构，代码模块化
- ✅ 使用Manager模式管理业务逻辑
- ✅ 遵循Material Design设计规范
- ✅ 功能测试全部通过

### 技术亮点
1. **清晰的架构设计**：用例图、序列图、类图完整展示了系统设计
2. **模块化代码结构**：便于维护和扩展
3. **完整的业务逻辑**：购物车、订单、地址管理功能完备
4. **良好的用户体验**：流畅的动画和交互设计

### 未来改进
- 集成后端服务，实现数据持久化
- 添加用户认证和在线支付功能
- 引入MVVM架构模式
- 使用Room数据库替代内存存储

### 致谢
感谢指导老师的悉心指导，感谢同学和朋友们的支持！

**谢谢！欢迎提问**
