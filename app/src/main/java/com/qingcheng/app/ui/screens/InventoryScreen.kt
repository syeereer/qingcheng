package com.qingcheng.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingcheng.app.domain.InventoryItem
import com.qingcheng.app.R
import com.qingcheng.app.data.settings.AppTheme
import com.qingcheng.app.ui.InventoryEditorState
import com.qingcheng.app.ui.theme.Ink
import com.qingcheng.app.ui.theme.GameInk
import com.qingcheng.app.ui.theme.GameLine
import com.qingcheng.app.ui.theme.GamePaper
import com.qingcheng.app.ui.theme.GamePaperDeep
import com.qingcheng.app.ui.theme.InkSoft
import com.qingcheng.app.ui.theme.Line
import com.qingcheng.app.ui.theme.Paper
import com.qingcheng.app.ui.theme.PaperDeep
import com.qingcheng.app.ui.theme.QcText
import com.qingcheng.app.ui.theme.Sky
import com.qingcheng.app.ui.theme.Tomato
import com.qingcheng.app.ui.theme.White
import com.qingcheng.app.ui.theme.LocalAppTheme

@Composable
fun InventoryScreen(
    items: List<InventoryItem>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (InventoryItem) -> Unit,
    onPlanMeal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameTheme = LocalAppTheme.current == AppTheme.GAME
    val screenBackground = if (gameTheme) GamePaper else Paper
    val fridgeBorder = if (gameTheme) GameInk else Ink
    val fridgeSurface = if (gameTheme) GamePaperDeep else White.copy(alpha = 0.38f)
    BackHandler(onBack = onBack)
    val shelves = listOf(
        items.filter { categoryFor(it.name) == 0 },
        items.filter { categoryFor(it.name) == 1 },
        items.filter { categoryFor(it.name) == 2 },
        items.filter { categoryFor(it.name) == 3 },
    )
    Column(
        modifier
            .fillMaxSize()
            .background(screenBackground)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(38.dp).background(PaperDeep, CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Ink)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("食材冰箱", style = QcText.ScreenTitle, color = Ink)
                Text("按层存放，下一餐会从这里取用", fontSize = 9.sp, color = InkSoft)
            }
            Box(
                Modifier.size(38.dp).border(1.dp, Line, CircleShape).clickable(onClick = onAdd),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "添加食材", tint = Ink)
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(PaperDeep, RoundedCornerShape(8.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(items.size.toString(), style = QcText.TileValue, color = Ink)
                    Text("当前食材种类", fontSize = 8.sp, color = InkSoft)
                }
                Row(
                    Modifier
                        .background(White, RoundedCornerShape(8.dp))
                        .border(1.dp, Line, RoundedCornerShape(8.dp))
                        .clickable(onClick = onPlanMeal)
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.SoupKitchen, contentDescription = null, modifier = Modifier.size(18.dp), tint = Ink)
                    Spacer(Modifier.width(6.dp))
                    Text("下一餐", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
            }
            Spacer(Modifier.height(13.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(fridgeSurface, RoundedCornerShape(18.dp))
                    .border(3.dp, fridgeBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                shelves.forEach { shelf ->
                    FridgeShelf(items = shelf, onEdit = onEdit)
                }
            }
        }
    }
}

@Composable
private fun FridgeShelf(
    items: List<InventoryItem>,
    onEdit: (InventoryItem) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(White.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 14.dp),
    ) {
        if (items.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
                Text("这一层还是空的", fontSize = 8.sp, color = InkSoft)
            }
        } else {
            items.chunked(3).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowItems.forEach { item ->
                        Column(
                            Modifier
                                .weight(1f)
                                .clickable { onEdit(item) }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val visual = foodVisual(item.name)
                            Box(
                                Modifier.size(72.dp).background(visual.background, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                IngredientImage(visual)
                            }
                            Text(
                                item.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Ink,
                                maxLines = 1,
                            )
                            Text(
                                "${formatAmount(item.amount)} ${item.unit}",
                                fontSize = 8.sp,
                                color = InkSoft,
                            )
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Line.copy(alpha = 0.6f), RoundedCornerShape(3.dp)),
        )
    }
}

@Composable
fun InventoryEditorDialog(
    state: InventoryEditorState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (state.itemId == null) "添加食材" else "编辑食材") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text("食材名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.amount,
                    onValueChange = onAmountChange,
                    label = { Text("数量") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.unit,
                    onValueChange = onUnitChange,
                    label = { Text("单位，例如 g、个、颗、份") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                state.error?.let { Text(it, fontSize = 9.sp, color = com.qingcheng.app.ui.theme.Tomato) }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("保存") } },
        dismissButton = {
            Row {
                if (state.itemId != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("删除")
                    }
                }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
    )
}

private data class FoodVisual(
    val iconName: String,
    val background: Color,
)

private val ingredientIconRules = listOf(
    """蛋糕|纸杯蛋糕|cake|cupcake""".toRegex(RegexOption.IGNORE_CASE) to "cupcake",
    """奶茶|珍珠奶茶|bubble tea""".toRegex(RegexOption.IGNORE_CASE) to "bubble-tea",
    """饮料盒|果汁盒|beverage box""".toRegex(RegexOption.IGNORE_CASE) to "beverage-box",
    """啤酒|beer""".toRegex(RegexOption.IGNORE_CASE) to "beer-mug",
    """红酒|葡萄酒|wine""".toRegex(RegexOption.IGNORE_CASE) to "wine-glass",
    """茶壶|茶叶|teapot|tea leaf""".toRegex(RegexOption.IGNORE_CASE) to "teapot",
    """鸡蛋|鸭蛋|鹅蛋|鹌鹑蛋|蛋黄|蛋白|egg""".toRegex(RegexOption.IGNORE_CASE) to "egg",
    """牛奶|酸奶|鲜奶|milk|yogurt""".toRegex(RegexOption.IGNORE_CASE) to "glass-of-milk",
    """牛油果|avocado""".toRegex(RegexOption.IGNORE_CASE) to "avocado",
    """奶油|黄油|牛油|butter""".toRegex(RegexOption.IGNORE_CASE) to "butter",
    """鸡毛菜|鱼腥草|牛心菜""".toRegex() to "leafy-green",
    """羊肚菌|鸡枞菌|鸡腿菇|牛肝菌|鸡油菌|猪肚菇|茶树菇""".toRegex() to "brown-mushroom",
    """火锅|麻辣烫|砂锅|炖菜|一锅|hot pot|pot of food""".toRegex(RegexOption.IGNORE_CASE) to "pot-of-food",
    """外卖|takeout""".toRegex(RegexOption.IGNORE_CASE) to "takeout-box",
    """汤面|牛肉面|拉面|泡面|方便面|米线|米粉|noodle soup""".toRegex(RegexOption.IGNORE_CASE) to "steaming-bowl",
    """炒菜|小炒|铁板|shallow pan""".toRegex(RegexOption.IGNORE_CASE) to "shallow-pan-of-food",
    """馅饼|手抓饼|煎饼|肉夹馍|stuffed flatbread""".toRegex(RegexOption.IGNORE_CASE) to "stuffed-flatbread",
    """咖喱|curry""".toRegex(RegexOption.IGNORE_CASE) to "curry-rice",
    """汉堡|hamburger|burger""".toRegex(RegexOption.IGNORE_CASE) to "hamburger",
    """鸡腿|鸡翅|鸡胸|鸡肉|鸡爪|整鸡|chicken|poultry""".toRegex(RegexOption.IGNORE_CASE) to "poultry-leg",
    """培根|bacon""".toRegex(RegexOption.IGNORE_CASE) to "bacon",
    """香肠|火腿|午餐肉|腊肠|hot dog|sausage""".toRegex(RegexOption.IGNORE_CASE) to "hot-dog",
    """龙虾|lobster""".toRegex(RegexOption.IGNORE_CASE) to "lobster",
    """炸虾|天妇罗虾|fried shrimp""".toRegex(RegexOption.IGNORE_CASE) to "fried-shrimp",
    """虾仁|虾|shrimp""".toRegex(RegexOption.IGNORE_CASE) to "shrimp",
    """鱼豆腐|鱼丸|鱼饼|鱼糕|fish cake""".toRegex(RegexOption.IGNORE_CASE) to "fish-cake-with-swirl",
    """鱿鱼|章鱼|墨鱼|squid|octopus""".toRegex(RegexOption.IGNORE_CASE) to "squid",
    """螃蟹|蟹|crab""".toRegex(RegexOption.IGNORE_CASE) to "crab",
    """生蚝|牡蛎|蚝|oyster""".toRegex(RegexOption.IGNORE_CASE) to "oyster",
    """河豚|blowfish""".toRegex(RegexOption.IGNORE_CASE) to "blowfish",
    """三文鱼|鳕鱼|带鱼|鱼|fish""".toRegex(RegexOption.IGNORE_CASE) to "fish",
    """排骨|羊排|牛排|大骨|meat on bone""".toRegex(RegexOption.IGNORE_CASE) to "meat-on-bone",
    """鸡|牛|猪|羊|排骨|里脊|肉馅|肉|chicken|beef|pork|meat""".toRegex(RegexOption.IGNORE_CASE) to "cut-of-meat",
    """饺子|馄饨|云吞|汤圆|dumpling""".toRegex(RegexOption.IGNORE_CASE) to "dumpling",
    """包子|馒头|花卷|flatbread""".toRegex(RegexOption.IGNORE_CASE) to "flatbread",
    """寿司|sushi""".toRegex(RegexOption.IGNORE_CASE) to "sushi",
    """便当|盖饭|bento""".toRegex(RegexOption.IGNORE_CASE) to "bento-box",
    """粥|汤|羹|bowl with spoon""".toRegex(RegexOption.IGNORE_CASE) to "bowl-with-spoon",
    """豆腐|豆干|豆皮|腐竹|黄豆|黑豆|红豆|绿豆|鹰嘴豆|豆类|beans|tofu""".toRegex(RegexOption.IGNORE_CASE) to "beans",
    """豆浆|豆奶|果汁|饮料|奶昔|cup with straw|soy milk""".toRegex(RegexOption.IGNORE_CASE) to "cup-with-straw",
    """咖啡|coffee|hot beverage""".toRegex(RegexOption.IGNORE_CASE) to "hot-beverage",
    """茶|teacup""".toRegex(RegexOption.IGNORE_CASE) to "teacup-without-handle",
    """奶酪|芝士|cheese""".toRegex(RegexOption.IGNORE_CASE) to "cheese-wedge",
    """蜂蜜|honey""".toRegex(RegexOption.IGNORE_CASE) to "honey-pot",
    """食用油|橄榄油|花生油|菜籽油|玉米油|cooking oil""".toRegex(RegexOption.IGNORE_CASE) to "cooking",
    """盐|酱油|生抽|老抽|醋|胡椒|调料|香料|salt|soy sauce|vinegar""".toRegex(RegexOption.IGNORE_CASE) to "salt",
    """果酱|花生酱|沙拉酱|豆瓣酱|辣椒酱|酱料|jam|sauce""".toRegex(RegexOption.IGNORE_CASE) to "jar",
    """辣椒|chili|hot pepper""".toRegex(RegexOption.IGNORE_CASE) to "hot-pepper",
    """青椒|彩椒|甜椒|柿子椒|bell pepper""".toRegex(RegexOption.IGNORE_CASE) to "bell-pepper",
    """西兰花|菜花|broccoli""".toRegex(RegexOption.IGNORE_CASE) to "broccoli",
    """番茄|西红柿|tomato""".toRegex(RegexOption.IGNORE_CASE) to "tomato",
    """胡萝卜|白萝卜|萝卜|carrot|radish""".toRegex(RegexOption.IGNORE_CASE) to "carrot",
    """黄瓜|cucumber""".toRegex(RegexOption.IGNORE_CASE) to "cucumber",
    """洋葱|onion""".toRegex(RegexOption.IGNORE_CASE) to "onion",
    """蒜|葱|姜|garlic|ginger""".toRegex(RegexOption.IGNORE_CASE) to "garlic",
    """茄子|eggplant""".toRegex(RegexOption.IGNORE_CASE) to "eggplant",
    """豌豆|荷兰豆|四季豆|豆角|pea|bean pod""".toRegex(RegexOption.IGNORE_CASE) to "pea-pod",
    """玉米|corn""".toRegex(RegexOption.IGNORE_CASE) to "ear-of-corn",
    """蘑菇|香菇|金针菇|口蘑|木耳|mushroom""".toRegex(RegexOption.IGNORE_CASE) to "brown-mushroom",
    """烤红薯|烤地瓜|roasted sweet potato""".toRegex(RegexOption.IGNORE_CASE) to "roasted-sweet-potato",
    """土豆|马铃薯|红薯|紫薯|山药|芋头|potato""".toRegex(RegexOption.IGNORE_CASE) to "potato",
    """柠檬|lemon""".toRegex(RegexOption.IGNORE_CASE) to "lemon",
    """葡萄|grape""".toRegex(RegexOption.IGNORE_CASE) to "grapes",
    """西瓜|watermelon""".toRegex(RegexOption.IGNORE_CASE) to "watermelon",
    """香瓜|哈密瓜|甜瓜|冬瓜|melon""".toRegex(RegexOption.IGNORE_CASE) to "melon",
    """板栗|栗子|chestnut""".toRegex(RegexOption.IGNORE_CASE) to "chestnut",
    """核桃|花生|腰果|杏仁|开心果|坚果|芝麻|peanut|nut""".toRegex(RegexOption.IGNORE_CASE) to "peanuts",
    """樱桃|cherry|cherries""".toRegex(RegexOption.IGNORE_CASE) to "cherries",
    """草莓|strawberry""".toRegex(RegexOption.IGNORE_CASE) to "strawberry",
    """蓝莓|blueberr""".toRegex(RegexOption.IGNORE_CASE) to "blueberries",
    """桃|peach""".toRegex(RegexOption.IGNORE_CASE) to "peach",
    """青苹果|green apple""".toRegex(RegexOption.IGNORE_CASE) to "green-apple",
    """苹果|apple""".toRegex(RegexOption.IGNORE_CASE) to "red-apple",
    """香蕉|banana""".toRegex(RegexOption.IGNORE_CASE) to "banana",
    """橙|橘|柑|柚|orange|tangerine""".toRegex(RegexOption.IGNORE_CASE) to "tangerine",
    """菠萝|pineapple""".toRegex(RegexOption.IGNORE_CASE) to "pineapple",
    """芒果|mango""".toRegex(RegexOption.IGNORE_CASE) to "mango",
    """猕猴桃|奇异果|kiwi""".toRegex(RegexOption.IGNORE_CASE) to "kiwi-fruit",
    """梨|pear""".toRegex(RegexOption.IGNORE_CASE) to "pear",
    """椰子|椰奶|coconut""".toRegex(RegexOption.IGNORE_CASE) to "coconut",
    """生菜|青菜|菠菜|油菜|空心菜|茼蒿|芥蓝|韭菜|芹菜|白菜|卷心菜|包菜|紫甘蓝|海带|紫菜|裙带菜|菜|lettuce|spinach|vegetable""".toRegex(RegexOption.IGNORE_CASE) to "leafy-green",
    """法棍|baguette""".toRegex(RegexOption.IGNORE_CASE) to "baguette-bread",
    """面包|吐司|bread|toast""".toRegex(RegexOption.IGNORE_CASE) to "bread",
    """燕麦|麦片|谷物|oat|cereal""".toRegex(RegexOption.IGNORE_CASE) to "bowl-with-spoon",
    """饭团|rice ball""".toRegex(RegexOption.IGNORE_CASE) to "rice-ball",
    """锅巴|米饼|米糕|米花|rice cracker""".toRegex(RegexOption.IGNORE_CASE) to "rice-cracker",
    """大米|生米|糙米|糯米|黑米|小米|藜麦|raw rice|sheaf""".toRegex(RegexOption.IGNORE_CASE) to "sheaf-of-rice",
    """面条|挂面|意面|乌冬|粉丝|粉|noodle|pasta""".toRegex(RegexOption.IGNORE_CASE) to "spaghetti",
    """饭|米|rice""".toRegex(RegexOption.IGNORE_CASE) to "cooked-rice",
    """罐头|canned""".toRegex(RegexOption.IGNORE_CASE) to "canned-food",
    """饼干|cookie|biscuit""".toRegex(RegexOption.IGNORE_CASE) to "cookie",
    """薯片|零食|popcorn|snack""".toRegex(RegexOption.IGNORE_CASE) to "popcorn",
    """巧克力|chocolate""".toRegex(RegexOption.IGNORE_CASE) to "chocolate-bar",
    """糖果|糖|candy""".toRegex(RegexOption.IGNORE_CASE) to "candy",
    """甜筒|雪糕|soft ice cream""".toRegex(RegexOption.IGNORE_CASE) to "soft-ice-cream",
    """冰淇淋|ice cream""".toRegex(RegexOption.IGNORE_CASE) to "ice-cream",
    """华夫饼|waffle""".toRegex(RegexOption.IGNORE_CASE) to "waffle",
)

private val topShelfIcons = setOf(
    "egg", "glass-of-milk", "butter", "cheese-wedge", "beans", "cup-with-straw",
    "hot-beverage", "teacup-without-handle", "bubble-tea", "beverage-box",
    "beer-mug", "wine-glass", "teapot", "honey-pot", "jar", "salt",
)

private val proteinShelfIcons = setOf(
    "poultry-leg", "bacon", "hot-dog", "lobster", "fried-shrimp", "shrimp",
    "fish-cake-with-swirl", "squid", "crab", "oyster", "blowfish", "fish",
    "meat-on-bone", "cut-of-meat", "egg",
)

private val drawerShelfIcons = setOf(
    "pot-of-food", "takeout-box", "steaming-bowl", "shallow-pan-of-food",
    "stuffed-flatbread", "curry-rice", "hamburger", "dumpling", "flatbread",
    "sushi", "bento-box", "bowl-with-spoon", "cooking", "baguette-bread",
    "bread", "rice-ball", "rice-cracker", "sheaf-of-rice", "spaghetti",
    "cooked-rice", "canned-food", "cookie", "popcorn", "chocolate-bar",
    "candy", "soft-ice-cream", "ice-cream", "waffle", "cupcake", "potato",
    "roasted-sweet-potato", "ear-of-corn", "chestnut", "peanuts",
)

private fun ingredientIconName(name: String): String =
    ingredientIconRules.firstOrNull { (pattern, _) -> pattern.containsMatchIn(name) }
        ?.second
        ?: "basket"

private fun categoryFor(name: String): Int = when (ingredientIconName(name)) {
    in topShelfIcons -> 0
    in proteinShelfIcons -> 2
    in drawerShelfIcons -> 3
    else -> 1
}

private fun foodVisual(name: String): FoodVisual {
    val iconName = ingredientIconName(name)
    val background = when (iconName) {
        in proteinShelfIcons -> Tomato.copy(alpha = 0.12f)
        in topShelfIcons -> Sky.copy(alpha = 0.12f)
        in drawerShelfIcons -> Color(0xFFF6EAD7)
        else -> Color(0xFFE8F3D2)
    }
    return FoodVisual(iconName = iconName, background = background)
}

@Composable
private fun IngredientImage(visual: FoodVisual) {
    val resourceId = foodIconResources[visual.iconName] ?: R.drawable.food_basket
    Image(
        painter = painterResource(resourceId),
        contentDescription = null,
        modifier = Modifier.size(62.dp),
        contentScale = ContentScale.Fit,
    )
}

private fun formatAmount(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
