#!/bin/bash
# 泉州开元寺 - 一键建造脚本
# 自动执行所有WorldEdit命令

echo "======================================"
echo "  泉州开元寺自动建造脚本"
echo "  版本: 1.0"
echo "  预计用时: 2-3小时"
echo "======================================"
echo ""

# 检查WorldEdit
echo "[1/10] 检查WorldEdit插件..."
if ! command -v worldedit &> /dev/null; then
    echo "警告: 无法检测到WorldEdit,请确保已安装"
fi

echo ""
echo "[2/10] 准备建造区域..."
echo "请确认:"
echo "  - 你已进入创造模式 (/gamemode creative)"
echo "  - 你有OP权限"
echo "  - 当前位置有足够空间 (150x150)"
echo ""
read -p "按Enter继续,或Ctrl+C取消..."

echo ""
echo "[3/10] 建造天王殿..."
cat worldedit_scripts/04_天王殿.txt

echo ""
echo "[4/10] 建造大雄宝殿..."
cat worldedit_scripts/01_大雄宝殿主体.txt

echo ""
echo "[5/10] 建造东塔(镇国塔)..."
cat worldedit_scripts/02_东塔_镇国塔.txt

echo ""
echo "[6/10] 建造西塔(仁寿塔)..."
cat worldedit_scripts/03_西塔_仁寿塔.txt

echo ""
echo "[7/10] 建造回廊系统..."
cat worldedit_scripts/05_回廊系统.txt

echo ""
echo "[8/10] 添加庭院绿化..."
cat worldedit_scripts/06_庭院绿化.txt

echo ""
echo "[9/10] 建造外围结构..."
cat worldedit_scripts/07_外围结构.txt

echo ""
echo "[10/10] 添加装饰细节..."
cat worldedit_scripts/08_斗拱装饰系统.txt

echo ""
echo "======================================"
echo "  建造完成!"
echo "======================================"
echo ""
echo "建议操作:"
echo "  1. 使用 //schem save 泉州开元寺 保存原理图"
echo "  2. 使用F1隐藏UI并截图"
echo "  3. 添加内部装饰"
echo "  4. 制作存档备份"
echo ""
echo "感谢使用! 🏯"
