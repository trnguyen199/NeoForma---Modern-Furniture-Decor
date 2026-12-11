# NeoForma Villa — Map Minecraft 1.21.1 (NeoForma / `noithat` Mod)

Map biệt thự 2 tầng + sân vườn, quán cafe ngoài trời và hồ bơi được xây dựng hoàn chỉnh cho **Minecraft 1.21.1**, sử dụng **đầy đủ 101/101 khối nội thất** của mod **NeoForma (`noithat`)**.

## Đường dẫn file Map
- **Thư mục world:** `maps/NeoForma-Villa-1.21.1/`
- **File nén tiện chia sẻ:** `maps/NeoForma-Villa-1.21.1.zip`
- **Ảnh chụp trong game:** `maps/screenshots/` (`house_1_front_exterior.png` .. `house_8_backyard_pool_sunset.png`)

## Hướng dẫn cài đặt & chơi (Minecraft 1.21.1)
1. Cài **Minecraft 1.21.1** kèm một trong các loader sau và bỏ đúng file mod từ `releases/1.21.1/` vào thư mục `.minecraft/mods/`:
   - **Fabric 1.21.1:** `releases/1.21.1/neoforma-fabric-1.21.1-1.2.0.jar` (+ Fabric API)
   - **NeoForge 1.21.1:** `releases/1.21.1/neoforma-neoforge-1.21.1-1.2.0.jar`
   - **Forge 1.21.1:** `releases/1.21.1/neoforma-forge-1.21.1-1.2.0.jar`
2. Copy thư mục `maps/NeoForma-Villa-1.21.1` vào thư mục `.minecraft/saves/` (hoặc giải nén `NeoForma-Villa-1.21.1.zip` vào đó).
3. Mở game, chọn Singleplayer → **NeoForma Villa (1.21.1)**.
   - Vị trí spawn ngay trước cổng **Flower Arch**, tay cầm sẵn **Paintbrush** (cọ sơn) để bạn có thể đổi màu sofa, gối, rèm, ghế, đèn... ngay lập tức.

## Các khu vực trong căn nhà
- **Sân trước & Hiên nhà:** Cổng `Flower Arch`, hàng rào `White Picket Fence`, `Mailbox` (đã có thư), `Direction Signpost`, `Garden Lamp Post`, `Park Bench`, `Bonsai Tree`, `Hanging Lantern`.
- **Tầng 1 — Phòng khách & Âm nhạc:** `Fireplace`, `Wall Picture Frame`, `Bookshelf`, `Grandfather Clock`, `Brass Wall Sconce`, `Curtain`, `Louvered Shutter`, `Roller Blind`, `Shoe Rack`, `Coat Rack`, `Grand Piano`, `Guitar Stand`, `Corner Shelf`, `Modern Heater`, `Patterned Rug`, bộ `Sofa` + `Armchair` + `Bean Bag` + `Ottoman` + `Coffee Table` + `Round Coffee Table` + `Side Table` + `Bedside Lamp`, `TV Stand` + `Flat Screen TV` + `Floor Speaker`, `Mini Aquarium`, `Ceiling Fan`.
- **Tầng 1 — Phòng ăn & Bếp:** `Crystal Chandelier`, `Dining Table` + `Dining Chair` + `Food Plate` + `Tea Set`, `Bar Counter` + `Bar Stool`, `Double Fridge`, `Kitchen Cabinet`, `Upper Kitchen Cabinet`, `Kitchen Sink`, `Gas Stove` + `Range Hood`, `Baking Oven`, `Microwave`, `Coffee Maker`, `Toaster`, `Knife Block`, `Kitchen Trash Bin`, `Kitchen Island` + `Cutting Board` + `Table Vase`, `Pot Rack`.
- **Tầng 1 — Phòng tắm & Giặt ủi:** `Bathtub`, `Shower Unit`, `Towel Rack`, `Bathroom Vanity`, `Mirror Lamp`, `Medicine Cabinet`, `Toilet`, `Toilet Paper Holder`, `Washing Machine`, `Bath Mat`, `Hanging Lantern`.
- **Tầng 2 — Phòng ngủ chính:** Giường đôi + `Bed Chest`, `Nightstand` + `Bedside Lamp` + `Alarm Clock`, `Wall Picture Frame`, `Patterned Rug` + `Throw Pillow`, `Wardrobe` x2, `Vanity Table`, `Jewelry Box`, `Floor Lamp`, `Armchair`, `Indoor Potted Plant`, `Ceiling Fan`, `Curtain`, `Roller Blind`.
- **Tầng 2 — Phòng làm việc & Xưởng chế tác:** `Furniture Workbench`, `Study Desk` + `Laptop Setup` + `Desk Lamp`, `Office Chair`, `Wall Bookshelf`, `Bookshelf`, `Corner Shelf`, `Floor Lamp`, `Indoor Potted Plant`.
- **Tầng 2 — Phòng trưng bày Vũ khí & Kho báu:** `Weapon Rack` (ngang & dọc), `Shield Rack`, `Helmet Stand`, `Display Pedestal`, `Locked Showcase`, `Treasure Chest`, `Decorative Statue`, `Candle Candelabra`, `Brass Wall Sconce`, `Crystal Chandelier`.
- **Sân sau, Cafe & Hồ bơi:** `Cafe Sign`, `Patio Umbrella Table`, `BBQ Grill`, `Outdoor Chess Table`, `Garden Swing`, `Garden Fountain`, `Birdhouse`, `Garden Wheelbarrow`, `Pool Lounger` và hồ bơi lát thạch anh.

## Tái tạo lại map từ mã nguồn
```powershell
.\gradlew.bat runBuildHouseMap
```
