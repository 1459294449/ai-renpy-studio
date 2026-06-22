-- MySQL dump 10.13  Distrib 8.0.46, for Linux (x86_64)
--
-- Host: localhost    Database: ai_renpy_studio
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `ai_renpy_studio`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `ai_renpy_studio` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `ai_renpy_studio`;

--
-- Table structure for table `assets`
--

DROP TABLE IF EXISTS `assets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `assets` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `asset_key` varchar(255) DEFAULT NULL,
  `asset_name` varchar(255) DEFAULT NULL,
  `asset_type` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `file_path` varchar(255) DEFAULT NULL,
  `project_id` bigint DEFAULT NULL,
  `prompt` varchar(2000) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `assets`
--

LOCK TABLES `assets` WRITE;
/*!40000 ALTER TABLE `assets` DISABLE KEYS */;
INSERT INTO `assets` VALUES (43,'lin_xia_normal','林夏 - 立绘','characterSprite','2026-05-19 19:39:53.820254','/uploads/images/9648b07d-e5c3-48da-91f7-1fd89942c07a.png',1,'anime style single character sprite for visual novel, full body, standing pose, transparent background, PNG transparent, isolated character only, high quality, clean lineart, anime illustration style, character name: 林夏, appearance: 黑色长发，穿着略显旧式的校服，神情清冷。整体气质神秘、柔和，带有一点忧伤。\n, personality: 温柔、安静、疏离，偶尔会露出悲伤的神情。她不轻易相信别人，但如果主角持续关心她，她会逐渐敞开心扉。说话方式含蓄，经常像是在回忆过去。\n, description: 放学后的旧教学楼里出现的神秘少女。她似乎认识主角，也知道许多被学校遗忘的往事。她总是在黄昏时分出现，夕阳落下后便会消失。\n, solo character, no background elements, no text, no name tag, no watermark, no caption'),(44,'chen_yu_normal','陈宇 - 立绘','characterSprite','2026-05-19 19:40:48.008670','/uploads/images/de08b132-c05d-4a0e-a7a7-90c8f5beb016.png',1,'anime style single character sprite for visual novel, full body, standing pose, transparent background, PNG transparent, isolated character only, high quality, clean lineart, anime illustration style, character name: 陈宇, appearance: 短发，穿着整洁的校服，经常背着书包或拿着手机。表情丰富，给人轻松可靠的感觉。\n, personality: 活泼、外向、好奇心强，喜欢开玩笑。遇到怪谈时嘴上说害怕，但又忍不住想知道真相。\n, description: 主角的同班好友，性格开朗，喜欢打听校园传闻。虽然平时看起来不太靠谱，但在关键时刻会帮助主角调查旧教学楼的秘密。\n, solo character, no background elements, no text, no name tag, no watermark, no caption'),(45,'zhou_teacher_normal','周老师 - 立绘','characterSprite','2026-05-19 19:41:08.944916','/uploads/images/fef2178b-8cbc-4559-a744-450497bcdbca.png',1,'anime style single character sprite for visual novel, full body, standing pose, transparent background, PNG transparent, isolated character only, high quality, clean lineart, anime illustration style, character name: 周老师, appearance: 三十多岁，长发束起，穿着朴素端庄。常拿着教案或书本，神情温和但带有疲惫感。\n, personality: 冷静、克制、责任感强。面对学生时温和，但一旦提到旧教学楼和多年前的事件，就会变得沉默。\n, description: 学校里的语文老师，也是少数知道旧教学楼往事的人。她对林夏的事情避而不谈，似乎在保护某个秘密。\n, solo character, no background elements, no text, no name tag, no watermark, no caption'),(46,'bg_old_corridor_sunset','旧教学楼走廊（黄昏）','background','2026-05-19 19:45:35.311948','/uploads/images/671ff3ed-0415-459d-a406-f0ed8e85209e.png',1,'日式校园旧教学楼三楼走廊，黄昏夕阳从窗户斜照进来，木质地板与略显陈旧的墙面，空气安静，带一点神秘感，空无一人，轻微悬疑氛围，anime style, visual novel background'),(47,'bg_old_corridor_sunset','旧教学楼走廊（黄昏）','background','2026-05-19 19:45:56.565104','/uploads/images/7f5d2e7d-e519-4343-9cbd-955c68b046c6.png',1,'日式校园旧教学楼三楼走廊，黄昏夕阳从窗户斜照进来，木质地板与略显陈旧的墙面，空气安静，带一点神秘感，空无一人，轻微悬疑氛围，anime style, visual novel background'),(48,'bg_old_classroom_evening','旧教室（傍晚）','background','2026-05-19 19:53:29.871459','/uploads/images/87a8551c-2a1b-4116-8d1d-638cc5e6c9eb.png',1,'旧教学楼里的空教室，黄昏阳光透过窗户洒在课桌上，教室安静无人，黑板、课桌、窗帘微微陈旧，带有回忆感与神秘氛围，anime style, visual novel background'),(49,'bg_rooftop_sunset','校园天台（黄昏）','background','2026-05-23 20:24:04.214401','/uploads/images/d54074d1-e9b4-4bb3-8bf5-ca4f6673fd75.png',1,'日本高中校园天台，傍晚天空染成橙红色，护栏、远处教学楼、微风吹动，氛围安静而略带忧伤，适合剧情谈心与揭露秘密，anime style, visual novel background'),(50,'bg_library_corner','图书馆角落','background','2026-05-23 20:30:04.331450','/uploads/images/7387d200-366e-4133-8466-62311468d36a.png',1,'校园图书馆安静角落，高书架、木质书桌、柔和室内光线，带一点旧资料室的感觉，氛围安静、适合查找旧档案和校园传闻，anime style, visual novel background'),(51,'bg_archive_room','旧资料室','background','2026-05-23 20:31:24.440746','/uploads/images/57a82802-b524-4181-916a-334a95ee06d2.png',1,'学校旧资料室，摆满旧文件柜和纸箱，灯光偏暗，空气中有灰尘感，略显封闭和神秘，适合调查过去事件线索，anime style, visual novel background'),(52,'voice_sample_lin_xia','林夏 音色示例','audio','2026-05-31 15:06:24.563830','/uploads/generated/voices/1/voice_sample_lin_xia_20260531150624.mp3',1,'少女感、清凉、活泼。'),(53,'voice_sample_chen_yu','陈宇 音色示例','audio','2026-05-31 15:09:40.862120','/uploads/generated/voices/1/voice_sample_chen_yu_20260531150940.mp3',1,'清爽明亮的年轻男声，带有校园少年感，声音干净自然、有活力。语速稍快，吐字清楚，语气轻松外向。'),(54,'voice_sample_zhou_teacher','周老师 音色示例','audio','2026-05-31 15:11:52.006229','/uploads/generated/voices/1/voice_sample_zhou_teacher_20260531151151.mp3',1,'成熟女性教师音色，三十多岁，声音温和、低柔、清晰，带有语文老师特有的沉稳和书卷气。语速适中偏慢，吐字标准，语气克制、有分寸，平时面对学生时温柔耐心，像一位可靠但有距离感的老师。\n\n声音里要带一点疲惫感和压抑感，情绪不外放，不会夸张地表达惊讶或恐惧，而是通过短暂停顿、压低声音和语气收紧来体现内心波动。'),(55,'voice_sample_narrator','旁白 音色示例','audio','2026-05-31 15:16:21.168032','/uploads/generated/voices/1/voice_sample_narrator_20260531151621.mp3',1,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(56,'voice_1_2_1780211781175','旁白 语音','audio','2026-05-31 15:16:23.387832','/uploads/generated/voices/1/voice_1_2_1780211781175_20260531151623.mp3',1,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(57,'voice_1_3_1780211792294','旁白 语音','audio','2026-05-31 15:16:34.192090','/uploads/generated/voices/1/voice_1_3_1780211792294_20260531151634.mp3',1,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(58,'voice_1_4_1780211800778','林夏 语音','audio','2026-05-31 15:16:41.450227','/uploads/generated/voices/1/voice_1_4_1780211800778_20260531151641.mp3',1,'少女感、清凉、活泼。'),(59,'voice_1_5_1780211805618','旁白 语音','audio','2026-05-31 15:16:46.776003','/uploads/generated/voices/1/voice_1_5_1780211805618_20260531151646.mp3',1,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(60,'voice_1_6_1780211814490','林夏 语音','audio','2026-05-31 15:16:55.657708','/uploads/generated/voices/1/voice_1_6_1780211814490_20260531151655.mp3',1,'少女感、清凉、活泼。'),(61,'voice_sample_lin_xia','林夏 音色示例','audio','2026-05-31 17:18:44.244772','/uploads/generated/voices/1/voice_sample_lin_xia_20260531171844.mp3',1,'少女感、清凉、活泼。'),(62,'probe_bgm_20260531225923','probe 20260531225923','audio','2026-05-31 23:01:29.126469','/uploads/generated/music/1/probe_bgm_20260531225923_20260531230129.mp3',1,'short warm instrumental bgm probe 20260531225923, loopable, no vocal'),(63,'probe_bgm_20260531231036','probe 20260531231036','audio','2026-05-31 23:12:29.079001','/uploads/generated/music/1/probe_bgm_20260531231036_20260531231229.mp3',1,'short warm instrumental bgm probe 20260531231036, loopable, no vocal'),(64,'bgm_daily','日常BGM','audio','2026-05-31 23:16:48.100911','/uploads/generated/music/2/bgm_daily_20260531231647.mp3',2,'轻快温暖的现代日常恋爱背景音乐，适合小区天台傍晚、邻居之间轻松拌嘴和逐渐熟悉的场景。旋律清新自然，带一点青春感和暧昧感，节奏中速偏轻快，不要太吵。以钢琴、木吉他、轻柔鼓点和少量弦乐铺底为主，整体氛围像夏末晚霞下的日常相遇，温柔、明亮、治愈，循环播放。'),(65,'bgm_game','游戏BGM','audio','2026-05-31 23:21:20.864098','/uploads/generated/music/2/bgm_game_20260531232120.mp3',2,'轻松活泼的电子流行背景音乐，适合夜晚客厅一起打游戏、朋友间打闹吐槽、恋爱喜剧氛围的场景。节奏明快但不要过于激烈，带一点像素游戏感和现代电子感，可以使用轻电子鼓、合成器、贝斯和清亮的旋律音色。整体感觉俏皮、有趣、年轻，带一点胜负欲和暧昧互动。'),(66,'bgm_rainy_romance','雨夜浪漫BGM','audio','2026-05-31 23:25:03.005931','/uploads/generated/music/2/bgm_rainy_romance_20260531232502.mp3',2,'温柔细腻的现代恋爱背景音乐，适合雨夜便利店、安静陪伴、生日天台、暧昧告白前夕和未完待续的场景。旋律柔和，有淡淡的心动和遗憾感，但不要悲伤。以钢琴、木吉他、轻弦乐和非常轻的环境氛围音为主，节奏缓慢，情绪从安静治愈逐渐变得温暖浪漫。整体氛围像夏末雨夜后即将到来的清晨，适合表现两个人关系悄悄改变，可循环播放。'),(67,'bg_rooftop_evening','小区天台_傍晚','background','2026-05-31 23:33:10.362252','/uploads/generated/images/2/bg_rooftop_evening_20260531233310.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代城市小区天台，傍晚黄昏时分，远处有城市楼房和柔和晚霞，天空呈橙粉色渐变，天台有护栏、通风管道、简单水泥地面，氛围安静温暖，适合青春日常恋爱视觉小说开场。画面干净细腻，日系 AVG 背景风格，柔和光影，16:9 横图，无人物，无文字，无水印。'),(68,'bg_pet_hospital_day','宠物医院_白天','background','2026-05-31 23:36:57.695008','/uploads/generated/images/2/bg_pet_hospital_day_20260531233657.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代宠物医院室内，白天，明亮整洁的接待区和诊疗空间，有前台、宠物用品架、宣传海报、等候椅、诊疗门牌和柔和自然光。整体氛围专业、温暖、干净，适合宠物体检和轻松日常对话场景。日系视觉小说背景风格，细腻室内光影，16:9 横图，无人物，无动物，无文字，无水印。'),(69,'bg_linyuan_livingroom_night','林远家客厅_夜晚','background','2026-05-31 23:38:49.697623','/uploads/generated/images/2/bg_linyuan_livingroom_night_20260531233849.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代年轻男性的公寓客厅，夜晚，温暖室内灯光，电视机和游戏主机摆在电视柜上，沙发前有茶几，茶几上有饮料和游戏手柄，房间布置简洁舒适，带一点设计师和宅文化气息。适合两个人晚上一起打游戏、轻松吐槽的恋爱喜剧场景。日系 AVG 视觉小说背景风格，16:9 横图，无人物，无文字，无水印。'),(70,'bg_convenience_store_rainy_night','小区楼下便利店_雨夜','background','2026-05-31 23:41:00.654345','/uploads/generated/images/2/bg_convenience_store_rainy_night_20260531234100.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代小区楼下便利店，雨夜，便利店落地玻璃窗透出温暖灯光，窗外街道被雨水打湿，地面有柔和倒影，店门口有雨棚和轻微雨雾，室内可见简单座位区和货架。氛围安静、治愈、略带心事，适合雨夜陪伴和情绪交流的恋爱视觉小说场景。日系 AVG 背景风格，细腻光影，16:9 横图，无人物，无文字，无水印。'),(71,'bg_rooftop_night','小区天台_夜晚','background','2026-05-31 23:42:09.788524','/uploads/generated/images/2/bg_rooftop_night_20260531234209.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代城市小区天台，夜晚，天空深蓝，远处城市灯光点点，天台护栏旁有柔和月光和晚风氛围，环境安静温柔，适合生日、项链礼物、暧昧约定的恋爱剧情高潮。画面浪漫但克制，日系视觉小说背景风格，光影细腻，16:9 横图，无人物，无文字，无水印。'),(72,'bg_apartment_corridor_night','公寓走廊_夜晚','background','2026-05-31 23:42:55.568864','/uploads/generated/images/2/bg_apartment_corridor_night_20260531234255.png',2,'visual novel background, Ren\'Py background asset, 16:9 wide composition, 1920x1080 resolution, landscape orientation, no characters, no text, no watermark, high quality anime background, 现代小区公寓楼走廊，夜晚，安静的室内走廊，墙面简洁，门牌和住户门清晰可见，顶部有柔和灯光，整体氛围安静、暧昧、带一点未说出口的秘密感。适合角色在家门口告别、留下悬念和未完待续的视觉小说尾声场景。日系 AVG 背景风格，16:9 横图，无人物，无文字，无水印。'),(73,'voice_sample_su_xiaoxiao','苏晓晓 音色示例','audio','2026-05-31 23:52:55.952220','/uploads/generated/voices/2/voice_sample_su_xiaoxiao_20260531235255.mp3',2,'年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。'),(74,'voice_sample_lin_yuan','林远 音色示例','audio','2026-05-31 23:52:57.144639','/uploads/generated/voices/2/voice_sample_lin_yuan_20260531235257.mp3',2,'年轻男性音色，清爽自然，语速适中，语气偏随意，带一点懒散和轻微调侃感。平时说话轻松平稳，不夸张；认真时声音会更柔和、更低一点，显得可靠又温柔。整体给人舒服、耐听、有陪伴感的感觉。'),(75,'voice_sample_pet_doctor','宠物医生 音色示例','audio','2026-05-31 23:53:07.717856','/uploads/generated/voices/2/voice_sample_pet_doctor_20260531235307.mp3',2,'成年女性音色，温和稳定，语速适中，吐字清晰，有专业感和亲和力。说话不快不慢，情绪克制，听起来令人安心，适合医生或职业女性角色。'),(97,'voice_sample_narrator','旁白 音色示例','audio','2026-06-01 08:25:02.585637','/uploads/generated/voices/2/voice_sample_narrator_20260601082502.mp3',2,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(98,'voice_34_2_1780273502599','旁白 语音','audio','2026-06-01 08:25:04.306239','/uploads/generated/voices/2/voice_34_2_1780273502599_20260601082504.mp3',2,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(99,'voice_34_3_1780273561635','旁白 语音','audio','2026-06-01 08:26:02.644850','/uploads/generated/voices/2/voice_34_3_1780273561635_20260601082602.mp3',2,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(100,'voice_34_5_1780273633060','苏晓晓 语音','audio','2026-06-01 08:27:14.142746','/uploads/generated/voices/2/voice_34_5_1780273633060_20260601082714.mp3',2,'年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。'),(101,'voice_34_6_1780360479389','林远 语音','audio','2026-06-02 08:34:41.758803','/uploads/generated/voices/2/voice_34_6_1780360479389_20260602083441.mp3',2,'年轻男性音色，清爽自然，语速适中，语气偏随意，带一点懒散和轻微调侃感。平时说话轻松平稳，不夸张；认真时声音会更柔和、更低一点，显得可靠又温柔。整体给人舒服、耐听、有陪伴感的感觉。'),(102,'voice_34_8_1780360561382','苏晓晓 语音','audio','2026-06-02 08:36:02.360145','/uploads/generated/voices/2/voice_34_8_1780360561382_20260602083602.mp3',2,'年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。'),(103,'voice_34_9_1780360581512','林远 语音','audio','2026-06-02 08:36:22.670835','/uploads/generated/voices/2/voice_34_9_1780360581512_20260602083622.mp3',2,'年轻男性音色，清爽自然，语速适中，语气偏随意，带一点懒散和轻微调侃感。平时说话轻松平稳，不夸张；认真时声音会更柔和、更低一点，显得可靠又温柔。整体给人舒服、耐听、有陪伴感的感觉。'),(104,'voice_34_10_1780360605592','旁白 语音','audio','2026-06-02 08:36:47.916559','/uploads/generated/voices/2/voice_34_10_1780360605592_20260602083647.mp3',2,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(105,'voice_34_11_1780360622665','旁白 语音','audio','2026-06-02 08:37:04.528834','/uploads/generated/voices/2/voice_34_11_1780360622665_20260602083704.mp3',2,'温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。'),(106,'voice_34_12_1780360648378','苏晓晓 语音','audio','2026-06-02 08:37:29.218695','/uploads/generated/voices/2/voice_34_12_1780360648378_20260602083729.mp3',2,'年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。'),(107,'voice_34_13_1780360686679','林远 语音','audio','2026-06-02 08:38:07.417719','/uploads/generated/voices/2/voice_34_13_1780360686679_20260602083807.mp3',2,'年轻男性音色，清爽自然，语速适中，语气偏随意，带一点懒散和轻微调侃感。平时说话轻松平稳，不夸张；认真时声音会更柔和、更低一点，显得可靠又温柔。整体给人舒服、耐听、有陪伴感的感觉。'),(108,'voice_34_15_1780360729383','苏晓晓 语音','audio','2026-06-02 08:38:50.737040','/uploads/generated/voices/2/voice_34_15_1780360729383_20260602083850.mp3',2,'年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。'),(109,'su_xiaoxiao_awkward','苏晓晓_awkward','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_awkward.png',2,NULL),(110,'su_xiaoxiao_blush','苏晓晓_blush','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_blush.png',2,NULL),(111,'su_xiaoxiao_bright_smile','苏晓晓_bright_smile','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_bright_smile.png',2,NULL),(112,'su_xiaoxiao_confused','苏晓晓_confused','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_confused.png',2,NULL),(113,'su_xiaoxiao_curious','苏晓晓_curious','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_curious.png',2,NULL),(114,'su_xiaoxiao_expectant','苏晓晓_expectant','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_expectant.png',2,NULL),(115,'su_xiaoxiao_helpless','苏晓晓_helpless','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_helpless.png',2,NULL),(116,'su_xiaoxiao_hold_laugh','苏晓晓_hold_laugh','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_hold_laugh.png',2,NULL),(117,'su_xiaoxiao_mysterious_smile','苏晓晓_mysterious_smile','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_mysterious_smile.png',2,NULL),(118,'su_xiaoxiao_proud','苏晓晓_proud','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_proud.png',2,NULL),(119,'su_xiaoxiao_serious','苏晓晓_serious','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_serious.png',2,NULL),(120,'su_xiaoxiao_shy','苏晓晓_shy','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_shy.png',2,NULL),(121,'su_xiaoxiao_smile','苏晓晓_smile','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_smile.png',2,NULL),(122,'su_xiaoxiao_startled','苏晓晓_startled','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_startled.png',2,NULL),(123,'su_xiaoxiao_stunned','苏晓晓_stunned','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_stunned.png',2,NULL),(124,'su_xiaoxiao_surprised','苏晓晓_surprised','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_surprised.png',2,NULL),(125,'su_xiaoxiao_thoughtful','苏晓晓_thoughtful','characterSprite','2026-06-07 15:42:29.000000','/uploads/generated/expressions/2/su_xiaoxiao_thoughtful.png',2,NULL),(126,'narrator_normal','旁白 默认立绘','characterSprite','2026-06-14 21:44:43.163243','/uploads/generated/sprite.png',2,'anime style single character sprite for visual novel, transparent PNG character sprite, knee-up or full-body composition, full character visible with some margin, centered character, standing pose, transparent background, PNG with alpha channel, portrait asset for Ren\'Py visual novel, designed for 1280x720 game screen, isolated character only, high quality, clean lineart, anime illustration style, character name: 旁白, gender: unspecified, appearance: not specified, personality: not specified, description: 系统默认旁白音色, solo character, no background elements, no cropped head, no cropped feet if full body, no text, no name tag, no watermark, no caption'),(127,'lin_yuan_normal','林远 默认立绘','characterSprite','2026-06-14 23:23:25.739942','/uploads/generated/sprites/2/lin_yuan_normal_20260614233841.png',2,'anime style single character sprite for visual novel, transparent PNG character sprite, knee-up or full-body composition, full character visible with some margin, centered character, standing pose, transparent background, PNG with alpha channel, portrait asset for Ren\'Py visual novel, designed for 1280x720 game screen, isolated character only, high quality, clean lineart, anime illustration style, character name: 林远, gender: male, appearance: 年轻男性，二十三岁左右，身形修长清瘦，整体干净自然。短黑发，发型略微蓬松随意，带一点不刻意打理的慵懒感。五官清秀耐看，眉眼温和，笑起来有一种轻松亲切的少年感。日常穿着简洁休闲，白色T恤外搭浅灰米色宽松衬衫，下身为深色修身长裤，搭配浅色运动鞋，整体风格低调、舒服，带一点都市青年和文艺设计师的气质。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n, personality: 表面随性懒散，喜欢用轻松和调侃的方式说话，看起来有点不着调，但实际上温柔细致、很会照顾人。平时不爱把情绪表达得太满，也不喜欢刻意表现自己，但会默默记住对方的喜好和需要。面对苏晓晓时常常一边吐槽一边配合，属于慢热型、可靠型男主。感情上不算外放，却会在关键时刻说出让人心动的话。\n, description: 二十三岁，毕业后在一家普通公司做设计的年轻人。生活原本平淡而规律，性格有些随性懒散，直到隔壁搬来苏晓晓后，日常开始慢慢变得热闹起来。他喜欢游戏、动画，也接一些外包设计，曾经写过小说，是个嘴上懒散、实际上很细心的人。\n, solo character, no background elements, no cropped head, no cropped feet if full body, no text, no name tag, no watermark, no caption'),(128,'su_xiaoxiao_normal','苏晓晓 默认立绘','characterSprite','2026-06-14 23:28:28.065679','/uploads/generated/sprite.png',2,'anime style single character sprite for visual novel, transparent PNG character sprite, knee-up or full-body composition, full character visible with some margin, centered character, standing pose, transparent background, PNG with alpha channel, portrait asset for Ren\'Py visual novel, designed for 1280x720 game screen, isolated character only, high quality, clean lineart, anime illustration style, character name: 苏晓晓, gender: female, appearance: 年轻女性，二十岁出头，身材纤细匀称，整体气质清爽明亮。深棕至黑色长发，高马尾造型，发尾自然微卷，额前有轻薄刘海和几缕碎发修饰脸型。五官甜美柔和，眼睛大而明亮，带温暖亲切的笑意。穿搭偏浅色系和日常轻职场风格，白色内搭配浅蓝色短袖开衫，搭配米白色高腰长裤和浅色运动鞋，佩戴工作证挂绳，衣服和配饰带有可爱的猫咪元素，整体感觉干净、利落、元气十足，符合宠物医院助理的身份。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n, personality: 活泼开朗，亲和力强，做事利落，笑容很有感染力。平时喜欢吐槽和逗林远，语气轻松自然，带一点俏皮感。对动物温柔有耐心，内心细腻，会认真记住别人对她的好。遇到暧昧话题时会害羞脸红，但表面上又会嘴硬。情绪低落时不会夸张外露，而是会安静下来，显得柔软又真实。\n, description: 林远隔壁新搬来的邻居，年龄与林远相仿，在一家宠物医院担任助理。她性格开朗，待人自然亲切，平时总是笑眯眯的，和林远因为送饼干、帮猫体检、日常相处而逐渐熟悉。看似只是普通邻居，实际上对林远似乎有着比“偶然相遇”更深一层的缘分与心思。\n, solo character, no background elements, no cropped head, no cropped feet if full body, no text, no name tag, no watermark, no caption'),(129,'pet_doctor_normal','宠物医生 默认立绘','characterSprite','2026-06-14 23:39:32.888626','/uploads/generated/sprites/2/pet_doctor_normal_20260614233931.png',2,'anime style single character sprite for visual novel, transparent PNG character sprite, knee-up or full-body composition, full character visible with some margin, centered character, standing pose, transparent background, PNG with alpha channel, portrait asset for Ren\'Py visual novel, designed for 1280x720 game screen, isolated character only, high quality, clean lineart, anime illustration style, character name: 宠物医生, gender: female, appearance: 年轻职业女性，年龄约二十七到三十五岁之间，身材高挑匀称，整体形象整洁专业。深色头发盘起或低束，发型利落，面容温和，眼神柔和而稳定。穿着白色宠物医生长外套，内搭浅蓝色衬衫，下身是浅色长裤和简洁低跟鞋，佩戴听诊器和工作证，手持病历板或夹板，整体视觉干净利落，带有温柔而可信赖的医护感。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n, personality: 专业理性，待人温和，做事干练，说话简洁清楚。面对宠物主人时有耐心，能够用平稳、轻松的方式说明情况，不会制造紧张感。整体气质成熟可靠，属于让人一看就会信任的职业型配角。\n, description: 宠物医院的医生，出场时间不长，但承担了体检说明和职业场景支撑的作用。她专业、温和、稳重，是宠物医院中令人安心的存在，也间接推动了林远和苏晓晓之间的互动发展。\n, solo character, no background elements, no cropped head, no cropped feet if full body, no text, no name tag, no watermark, no caption');
/*!40000 ALTER TABLE `assets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `characters`
--

DROP TABLE IF EXISTS `characters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `characters` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `appearance` varchar(255) DEFAULT NULL,
  `character_key` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `display_name` varchar(255) DEFAULT NULL,
  `gender` varchar(255) DEFAULT NULL,
  `personality` varchar(255) DEFAULT NULL,
  `project_id` bigint DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `voice_id` varchar(255) DEFAULT NULL,
  `voice_prompt` varchar(1000) DEFAULT NULL,
  `voice_sample_path` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `characters`
--

LOCK TABLES `characters` WRITE;
/*!40000 ALTER TABLE `characters` DISABLE KEYS */;
INSERT INTO `characters` VALUES (1,'黑色长发，穿着略显旧式的校服，神情清冷。整体气质神秘、柔和，带有一点忧伤。\n','lin_xia','2026-05-18 15:17:05.693148','放学后的旧教学楼里出现的神秘少女。她似乎认识主角，也知道许多被学校遗忘的往事。她总是在黄昏时分出现，夕阳落下后便会消失。\n','林夏','male','温柔、安静、疏离，偶尔会露出悲伤的神情。她不轻易相信别人，但如果主角持续关心她，她会逐渐敞开心扉。说话方式含蓄，经常像是在回忆过去。\n',1,'2026-05-31 17:18:44.277323','cosyvoice-v3.5-flash-vd-linxia-28227e6a6331412fad021643707e3f49','少女感、清凉、活泼。','/uploads/generated/voices/1/voice_sample_lin_xia_20260531171844.mp3'),(2,'短发，穿着整洁的校服，经常背着书包或拿着手机。表情丰富，给人轻松可靠的感觉。\n','chen_yu','2026-05-18 15:17:26.469964','主角的同班好友，性格开朗，喜欢打听校园传闻。虽然平时看起来不太靠谱，但在关键时刻会帮助主角调查旧教学楼的秘密。\n','陈宇','male','活泼、外向、好奇心强，喜欢开玩笑。遇到怪谈时嘴上说害怕，但又忍不住想知道真相。\n',1,'2026-05-31 15:09:40.869511','cosyvoice-v3.5-flash-vd-chenyu-ac108609c93345bcb4794c8318bc6590','清爽明亮的年轻男声，带有校园少年感，声音干净自然、有活力。语速稍快，吐字清楚，语气轻松外向。','/uploads/generated/voices/1/voice_sample_chen_yu_20260531150940.mp3'),(3,'三十多岁，长发束起，穿着朴素端庄。常拿着教案或书本，神情温和但带有疲惫感。\n','zhou_teacher','2026-05-18 15:17:53.841294','学校里的语文老师，也是少数知道旧教学楼往事的人。她对林夏的事情避而不谈，似乎在保护某个秘密。\n','周老师','female','冷静、克制、责任感强。面对学生时温和，但一旦提到旧教学楼和多年前的事件，就会变得沉默。\n',1,'2026-05-31 15:11:52.009261','cosyvoice-v3.5-flash-vd-zhouteache-6774c430a2214f009c9f1cfe23de286b','成熟女性教师音色，三十多岁，声音温和、低柔、清晰，带有语文老师特有的沉稳和书卷气。语速适中偏慢，吐字标准，语气克制、有分寸，平时面对学生时温柔耐心，像一位可靠但有距离感的老师。\n\n声音里要带一点疲惫感和压抑感，情绪不外放，不会夸张地表达惊讶或恐惧，而是通过短暂停顿、压低声音和语气收紧来体现内心波动。','/uploads/generated/voices/1/voice_sample_zhou_teacher_20260531151151.mp3'),(4,NULL,'narrator','2026-05-31 15:16:14.305937','系统默认旁白音色','旁白',NULL,NULL,1,'2026-05-31 15:16:21.173154','cosyvoice-v3.5-flash-vd-narrator-445b6690b5ba49e49c3346c2b9232485','温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。','/uploads/generated/voices/1/voice_sample_narrator_20260531151621.mp3'),(5,'年轻女性，二十岁出头，身材纤细匀称，整体气质清爽明亮。深棕至黑色长发，高马尾造型，发尾自然微卷，额前有轻薄刘海和几缕碎发修饰脸型。五官甜美柔和，眼睛大而明亮，带温暖亲切的笑意。穿搭偏浅色系和日常轻职场风格，白色内搭配浅蓝色短袖开衫，搭配米白色高腰长裤和浅色运动鞋，佩戴工作证挂绳，衣服和配饰带有可爱的猫咪元素，整体感觉干净、利落、元气十足，符合宠物医院助理的身份。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n','su_xiaoxiao','2026-05-31 23:50:57.034583','林远隔壁新搬来的邻居，年龄与林远相仿，在一家宠物医院担任助理。她性格开朗，待人自然亲切，平时总是笑眯眯的，和林远因为送饼干、帮猫体检、日常相处而逐渐熟悉。看似只是普通邻居，实际上对林远似乎有着比“偶然相遇”更深一层的缘分与心思。\n','苏晓晓','female','活泼开朗，亲和力强，做事利落，笑容很有感染力。平时喜欢吐槽和逗林远，语气轻松自然，带一点俏皮感。对动物温柔有耐心，内心细腻，会认真记住别人对她的好。遇到暧昧话题时会害羞脸红，但表面上又会嘴硬。情绪低落时不会夸张外露，而是会安静下来，显得柔软又真实。\n',2,'2026-05-31 23:52:55.980176','cosyvoice-v3.5-flash-vd-suxiaoxiao-5c4847edd4e147fb9c4d263e9c7ab277','年轻女性音色，清亮甜美，语速稍快，语气自然活泼，带一点俏皮与元气感。和熟人说话时轻松亲近，吐槽时带笑意，害羞时声音会变软，认真或安慰人时则显得温柔细腻，有亲和力。','/uploads/generated/voices/2/voice_sample_su_xiaoxiao_20260531235255.mp3'),(6,'年轻男性，二十三岁左右，身形修长清瘦，整体干净自然。短黑发，发型略微蓬松随意，带一点不刻意打理的慵懒感。五官清秀耐看，眉眼温和，笑起来有一种轻松亲切的少年感。日常穿着简洁休闲，白色T恤外搭浅灰米色宽松衬衫，下身为深色修身长裤，搭配浅色运动鞋，整体风格低调、舒服，带一点都市青年和文艺设计师的气质。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n','lin_yuan','2026-05-31 23:51:36.198104','二十三岁，毕业后在一家普通公司做设计的年轻人。生活原本平淡而规律，性格有些随性懒散，直到隔壁搬来苏晓晓后，日常开始慢慢变得热闹起来。他喜欢游戏、动画，也接一些外包设计，曾经写过小说，是个嘴上懒散、实际上很细心的人。\n','林远','male','表面随性懒散，喜欢用轻松和调侃的方式说话，看起来有点不着调，但实际上温柔细致、很会照顾人。平时不爱把情绪表达得太满，也不喜欢刻意表现自己，但会默默记住对方的喜好和需要。面对苏晓晓时常常一边吐槽一边配合，属于慢热型、可靠型男主。感情上不算外放，却会在关键时刻说出让人心动的话。\n',2,'2026-05-31 23:52:57.147647','cosyvoice-v3.5-flash-vd-linyuan-d894e117bd3d4fe2a2e7b21c451686e7','年轻男性音色，清爽自然，语速适中，语气偏随意，带一点懒散和轻微调侃感。平时说话轻松平稳，不夸张；认真时声音会更柔和、更低一点，显得可靠又温柔。整体给人舒服、耐听、有陪伴感的感觉。','/uploads/generated/voices/2/voice_sample_lin_yuan_20260531235257.mp3'),(7,'年轻职业女性，年龄约二十七到三十五岁之间，身材高挑匀称，整体形象整洁专业。深色头发盘起或低束，发型利落，面容温和，眼神柔和而稳定。穿着白色宠物医生长外套，内搭浅蓝色衬衫，下身是浅色长裤和简洁低跟鞋，佩戴听诊器和工作证，手持病历板或夹板，整体视觉干净利落，带有温柔而可信赖的医护感。立绘风格为日系恋爱视觉小说风，全身像，纯净背景。\n','pet_doctor','2026-05-31 23:52:09.064501','宠物医院的医生，出场时间不长，但承担了体检说明和职业场景支撑的作用。她专业、温和、稳重，是宠物医院中令人安心的存在，也间接推动了林远和苏晓晓之间的互动发展。\n','宠物医生','female','专业理性，待人温和，做事干练，说话简洁清楚。面对宠物主人时有耐心，能够用平稳、轻松的方式说明情况，不会制造紧张感。整体气质成熟可靠，属于让人一看就会信任的职业型配角。\n',2,'2026-05-31 23:53:07.721117','cosyvoice-v3.5-flash-vd-petdoctor-cb205935dbab4beb8c1c391bb2371530','成年女性音色，温和稳定，语速适中，吐字清晰，有专业感和亲和力。说话不快不慢，情绪克制，听起来令人安心，适合医生或职业女性角色。','/uploads/generated/voices/2/voice_sample_pet_doctor_20260531235307.mp3'),(8,NULL,'narrator','2026-06-01 08:24:54.744826','系统默认旁白音色','旁白',NULL,NULL,2,'2026-06-01 08:25:02.594508','cosyvoice-v3.5-flash-vd-narrator-a73f7da7a7d74b8d960e0b5df0d3aa91','温和清晰的中文旁白音色，语速适中，情绪稳定，适合视觉小说叙事。','/uploads/generated/voices/2/voice_sample_narrator_20260601082502.mp3');
/*!40000 ALTER TABLE `characters` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `choices`
--

DROP TABLE IF EXISTS `choices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `choices` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `choice_text` varchar(255) DEFAULT NULL,
  `project_id` bigint DEFAULT NULL,
  `sort_order` int DEFAULT NULL,
  `source_node_id` bigint DEFAULT NULL,
  `target_node_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `choices`
--

LOCK TABLES `choices` WRITE;
/*!40000 ALTER TABLE `choices` DISABLE KEYS */;
INSERT INTO `choices` VALUES (1,'追问她是谁',1,0,1,2),(2,'转身离开',1,0,1,3),(3,'答应帮她寻找旧校刊',1,0,2,4),(4,'回头看她',1,0,3,4),(33,'爽快地答应她',2,0,34,35),(34,'先逗逗她再说',2,0,34,36),(35,'',2,0,35,37),(36,'',2,0,37,38),(37,'',2,0,38,39),(38,'',2,0,39,40),(39,'追问她到底什么意思',2,0,40,41),(40,'忍住了，等她自己说出来',2,0,40,42),(41,'',2,0,36,37);
/*!40000 ALTER TABLE `choices` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gui_configs`
--

DROP TABLE IF EXISTS `gui_configs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gui_configs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dialog_bg_color` varchar(255) DEFAULT NULL,
  `dialog_border_color` varchar(255) DEFAULT NULL,
  `dialog_box_image` varchar(255) DEFAULT NULL,
  `enable_notify` bit(1) DEFAULT NULL,
  `enable_sound` bit(1) DEFAULT NULL,
  `enable_voice` bit(1) DEFAULT NULL,
  `font_family` varchar(255) DEFAULT NULL,
  `font_size` int DEFAULT NULL,
  `game_version` varchar(255) DEFAULT NULL,
  `main_menu_bg` varchar(255) DEFAULT NULL,
  `nameplate_color` varchar(255) DEFAULT NULL,
  `nameplate_font_size` int DEFAULT NULL,
  `nameplate_image` varchar(255) DEFAULT NULL,
  `project_id` bigint NOT NULL,
  `show_game_title` bit(1) DEFAULT NULL,
  `text_color` varchar(255) DEFAULT NULL,
  `theme_color` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKsg3m9ykkycs4miev63jcbj4d0` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gui_configs`
--

LOCK TABLES `gui_configs` WRITE;
/*!40000 ALTER TABLE `gui_configs` DISABLE KEYS */;
INSERT INTO `gui_configs` VALUES (4,'rgba(0,0,0,0.75)','#003d51',NULL,_binary '',_binary '',_binary '','DejaVuSans',33,'1.0',NULL,'#003d51',45,NULL,1,_binary '','#ffffff','#003d51'),(5,'rgba(0,0,0,0.65)','#000000',NULL,_binary '',_binary '',_binary '','DejaVuSans',22,'1.0',NULL,'#00b8c3',30,NULL,2,_binary '','#ffffff','#00b8c3');
/*!40000 ALTER TABLE `gui_configs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `node_blocks`
--

DROP TABLE IF EXISTS `node_blocks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `node_blocks` (
  `node_id` bigint NOT NULL,
  `asset_key` varchar(255) DEFAULT NULL,
  `character_key` varchar(255) DEFAULT NULL,
  `music_action` varchar(255) DEFAULT NULL,
  `position` varchar(255) DEFAULT NULL,
  `sprite_size` varchar(255) DEFAULT NULL,
  `text` varchar(255) DEFAULT NULL,
  `transition` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  `voice_asset_key` varchar(255) DEFAULT NULL,
  `voice_file_path` varchar(255) DEFAULT NULL,
  `block_order` int NOT NULL,
  PRIMARY KEY (`node_id`,`block_order`),
  CONSTRAINT `FKepa3e69bk6rpvinkrd03tq5ef` FOREIGN KEY (`node_id`) REFERENCES `nodes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `node_blocks`
--

LOCK TABLES `node_blocks` WRITE;
/*!40000 ALTER TABLE `node_blocks` DISABLE KEYS */;
INSERT INTO `node_blocks` VALUES (1,'bg_old_corridor_sunset',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,0),(1,NULL,NULL,NULL,NULL,NULL,'放学后的旧教学楼安静得有些异常。夕阳穿过走廊尽头的窗户，把地面染成昏黄的颜色。\n',NULL,'narration','voice_1_2_1780211781175','/uploads/generated/voices/1/voice_1_2_1780211781175_20260531151623.mp3',1),(1,NULL,NULL,NULL,NULL,NULL,'你只是回来拿落下的笔记本，却在三楼教室门口看见了一个陌生的少女。\n',NULL,'narration','voice_1_3_1780211792294','/uploads/generated/voices/1/voice_1_3_1780211792294_20260531151634.mp3',2),(1,'lin_xia_normal','lin_xia',NULL,'left',NULL,NULL,NULL,'show',NULL,NULL,3),(1,NULL,'lin_xia',NULL,NULL,NULL,'你终于来了。\n',NULL,'say','voice_1_4_1780211800778','/uploads/generated/voices/1/voice_1_4_1780211800778_20260531151641.mp3',4),(1,NULL,NULL,NULL,NULL,NULL,'她轻声说出这句话，像是已经在这里等了你很久。\n',NULL,'narration','voice_1_5_1780211805618','/uploads/generated/voices/1/voice_1_5_1780211805618_20260531151646.mp3',5),(1,NULL,'lin_xia',NULL,NULL,NULL,'在太阳落下之前，你还有一点时间。\n',NULL,'say','voice_1_6_1780211814490','/uploads/generated/voices/1/voice_1_6_1780211814490_20260531151655.mp3',6),(2,'bg_old_classroom_evening',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,0),(2,'lin_xia_normal','lin_xia',NULL,'center',NULL,NULL,NULL,'show',NULL,NULL,1),(2,NULL,'lin_xia',NULL,NULL,NULL,'你果然还是问了。\n',NULL,'say',NULL,NULL,2),(2,NULL,'lin_xia',NULL,NULL,NULL,'我叫林夏。至少……以前是这个名字。\n',NULL,'say',NULL,NULL,3),(2,NULL,NULL,NULL,NULL,NULL,'她望向空荡的教室。课桌整齐地排列着，可你总觉得这里曾经发生过什么。\n',NULL,'narration',NULL,NULL,4),(2,NULL,'lin_xia',NULL,NULL,NULL,'如果你真的想知道真相，就去图书馆找一本没有登记编号的旧校刊。\n',NULL,'say',NULL,NULL,5),(3,'bg_old_corridor_sunset',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,0),(3,NULL,NULL,NULL,NULL,NULL,'你强迫自己移开视线，转身朝楼梯口走去。\n',NULL,'narration',NULL,NULL,1),(3,NULL,NULL,NULL,NULL,NULL,'可是身后的脚步声没有响起。那个少女没有追来，只是静静地站在原地。\n',NULL,'narration',NULL,NULL,2),(3,NULL,'lin_xia',NULL,NULL,NULL,'这一次，你也要离开吗？\n',NULL,'say',NULL,NULL,3),(3,NULL,NULL,NULL,NULL,NULL,'你停下脚步。明明不认识她，可这句话却让你心口一紧。\n',NULL,'narration',NULL,NULL,4),(4,'bg_library_corner',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,0),(4,NULL,NULL,NULL,NULL,NULL,'第二天傍晚，你在图书馆最深处的书架后，找到了一本泛黄的旧校刊。\n',NULL,'narration',NULL,NULL,1),(4,NULL,NULL,NULL,NULL,NULL,'校刊最后一页夹着一张照片。照片里的少女站在旧教学楼前，笑容安静而温柔。\n',NULL,'narration',NULL,NULL,2),(4,NULL,NULL,NULL,NULL,NULL,'照片下方写着她的名字：林夏。\n',NULL,'narration',NULL,NULL,3),(4,'bg_old_corridor_sunset',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,4),(4,NULL,'lin_xia',NULL,NULL,NULL,'原来……还有人记得我。\n',NULL,'say',NULL,NULL,5),(4,NULL,NULL,NULL,NULL,NULL,'夕阳慢慢落下，她的身影在光里变得透明。\n',NULL,'narration',NULL,NULL,6),(4,NULL,'lin_xia',NULL,NULL,NULL,'谢谢你。这一次，我终于可以离开这里了。\n',NULL,'say',NULL,NULL,7),(4,NULL,NULL,NULL,NULL,NULL,'旧教学楼重新安静下来。只是从那天以后，三楼走廊再也没有出现过那个等待黄昏的少女。\n',NULL,'narration',NULL,NULL,8),(34,'bgm_daily',NULL,'play',NULL,NULL,NULL,NULL,'music',NULL,NULL,0),(34,'bg_rooftop_evening',NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,1),(34,NULL,NULL,NULL,NULL,NULL,'我叫林远，二十三岁，毕业后在一家普通公司做设计。生活平淡得像白开水。',NULL,'narration','voice_34_2_1780273502599','/uploads/generated/voices/2/voice_34_2_1780273502599_20260601082504.mp3',2),(34,NULL,NULL,NULL,NULL,NULL,'直到上个月，隔壁搬来了一个女生。',NULL,'narration','voice_34_3_1780273561635','/uploads/generated/voices/2/voice_34_3_1780273561635_20260601082602.mp3',3),(34,'su_xiaoxiao_smile','su_xiaoxiao',NULL,'left','small',NULL,NULL,'show',NULL,NULL,4),(34,NULL,'su_xiaoxiao',NULL,NULL,NULL,'“林远！你又在这儿偷懒啊？”',NULL,'say','voice_34_5_1780273633060','/uploads/generated/voices/2/voice_34_5_1780273633060_20260601082714.mp3',5),(34,NULL,'lin_yuan',NULL,NULL,NULL,'什么偷懒，这叫寻找设计灵感。',NULL,'say','voice_34_6_1780360479389','/uploads/generated/voices/2/voice_34_6_1780360479389_20260602083441.mp3',6),(34,'su_xiaoxiao_hold_laugh','su_xiaoxiao',NULL,'center','medium',NULL,NULL,'show',NULL,NULL,7),(34,NULL,'su_xiaoxiao',NULL,NULL,NULL,'看着晚霞发呆算哪门子灵感。',NULL,'say','voice_34_8_1780360561382','/uploads/generated/voices/2/voice_34_8_1780360561382_20260602083602.mp3',8),(34,NULL,'lin_yuan',NULL,NULL,NULL,'偷得浮生半日闲，意境的积累当然是灵感啦。',NULL,'say','voice_34_9_1780360581512','/uploads/generated/voices/2/voice_34_9_1780360581512_20260602083622.mp3',9),(34,NULL,NULL,NULL,NULL,NULL,'苏晓晓是我隔壁新搬来的邻居，年龄和我差不多，在一家宠物医院当助理。她总是笑眯眯的，头发扎成马尾，看起来很利落。',NULL,'narration','voice_34_10_1780360605592','/uploads/generated/voices/2/voice_34_10_1780360605592_20260602083647.mp3',10),(34,NULL,NULL,NULL,NULL,NULL,'搬来第一天就来敲门送了自己烤的饼干，然后我们就这样莫名其妙地熟了起来。',NULL,'narration','voice_34_11_1780360622665','/uploads/generated/voices/2/voice_34_11_1780360622665_20260602083704.mp3',11),(34,NULL,'su_xiaoxiao',NULL,NULL,NULL,'对了，你周末有空吗？',NULL,'say','voice_34_12_1780360648378','/uploads/generated/voices/2/voice_34_12_1780360648378_20260602083729.mp3',12),(34,NULL,'lin_yuan',NULL,NULL,NULL,'有啊，怎么了？',NULL,'say','voice_34_13_1780360686679','/uploads/generated/voices/2/voice_34_13_1780360686679_20260602083807.mp3',13),(34,'su_xiaoxiao_serious','su_xiaoxiao',NULL,'right','large',NULL,NULL,'show',NULL,NULL,14),(34,NULL,'su_xiaoxiao',NULL,NULL,NULL,'我家那只猫要带去体检，我一个人连洗澡都搞不定它。',NULL,'say','voice_34_15_1780360729383','/uploads/generated/voices/2/voice_34_15_1780360729383_20260602083850.mp3',15),(43,NULL,NULL,NULL,'center','small',NULL,NULL,'show',NULL,NULL,0),(43,NULL,NULL,NULL,NULL,NULL,NULL,NULL,'scene',NULL,NULL,1),(43,NULL,NULL,'play',NULL,NULL,NULL,NULL,'music',NULL,NULL,2);
/*!40000 ALTER TABLE `node_blocks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nodes`
--

DROP TABLE IF EXISTS `nodes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nodes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `label_name` varchar(255) DEFAULT NULL,
  `node_type` varchar(255) DEFAULT NULL,
  `positionx` double DEFAULT NULL,
  `positiony` double DEFAULT NULL,
  `project_id` bigint DEFAULT NULL,
  `summary` varchar(500) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nodes`
--

LOCK TABLES `nodes` WRITE;
/*!40000 ALTER TABLE `nodes` DISABLE KEYS */;
INSERT INTO `nodes` VALUES (1,'2026-05-18 15:23:33.802595','start','start',60,160,1,NULL,'偶遇','2026-05-31 15:16:55.659212'),(2,'2026-05-18 16:29:43.256454','talk_after_meeting','normal',360,-20,1,NULL,'黄昏教室','2026-05-24 14:45:10.954057'),(3,'2026-05-18 16:30:03.200477','leave_corridor','normal',380,300,1,NULL,'走廊尽头','2026-05-18 16:43:20.132011'),(4,'2026-05-18 16:37:36.956657','ending_forgotten_name','ending',720,60,1,NULL,'被遗忘的名字','2026-05-18 16:49:12.662746'),(34,'2026-05-31 20:23:40.805732','sc-01','normal',80,296.25,2,NULL,'SC-01','2026-06-02 08:38:50.740435'),(35,'2026-05-31 20:24:06.949982','sc_02a','normal',380,180,2,NULL,'SC-02A','2026-05-31 20:24:06.949982'),(36,'2026-05-31 20:24:43.158590','sc_02b','normal',380,420,2,NULL,'SC-02B','2026-05-31 20:24:43.158590'),(37,'2026-05-31 20:26:02.614987','sc-03','normal',680,172.5,2,NULL,'SC-03','2026-05-31 20:26:02.614987'),(38,'2026-05-31 20:26:21.178765','sc-04','normal',980,172.5,2,NULL,'SC-04','2026-05-31 20:26:21.178765'),(39,'2026-05-31 20:26:37.386247','sc-05','normal',1280,172.5,2,NULL,'SC-05','2026-05-31 20:26:37.386247'),(40,'2026-05-31 20:26:52.464045','sc-06','normal',1580,172.5,2,NULL,'SC-06','2026-05-31 20:26:52.464045'),(41,'2026-05-31 20:27:06.978428','sc-07a','normal',1880,90,2,NULL,'SC-07A','2026-05-31 20:27:06.978428'),(42,'2026-05-31 20:27:21.996440','sc-07b','normal',1880,255,2,NULL,'SC-07B','2026-05-31 20:27:21.996440'),(43,'2026-06-09 11:23:46.444767','l1','normal',80,20,3,NULL,'1','2026-06-09 11:23:46.444767');
/*!40000 ALTER TABLE `nodes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `projects`
--

DROP TABLE IF EXISTS `projects`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `projects` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `art_style` varchar(1000) DEFAULT NULL,
  `cover_image` varchar(1000) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `narrative_style` varchar(1000) DEFAULT NULL,
  `owner_id` bigint DEFAULT NULL,
  `setting_text` varchar(4000) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `projects`
--

LOCK TABLES `projects` WRITE;
/*!40000 ALTER TABLE `projects` DISABLE KEYS */;
INSERT INTO `projects` VALUES (1,'','/uploads/images/671ff3ed-0415-459d-a406-f0ed8e85209e.png','2026-05-24 18:32:30.026950','在放学后的旧校舍中，主角将与神秘少女相遇，少女又有什么故事呢，校园传闻背后的真相究竟是什么？','秘闻','',53,NULL,'active','2026-06-07 14:10:02.000000'),(2,NULL,'/uploads/generated/images/2/bg_rooftop_evening_20260531233310.png','2026-05-31 20:20:23.289074','林远是一名二十三岁的普通设计师，毕业后的生活平淡而松散。直到隔壁搬来开朗利落的宠物医院助理苏晓晓，他的日常开始被晚霞、猫、游戏、雨夜泡面和一次次偶然相遇填满。两人在轻松的邻里互动中逐渐靠近，而苏晓晓一句“我搬来这里，不是偶然”，也让这段关系藏下了新的悬念。','远林无人知晓',NULL,53,'这是一个现代都市日常恋爱故事，背景设定在普通小区及其周边生活圈。故事整体风格轻松、温暖、带有青春暧昧感，核心围绕二十三岁的设计师林远与隔壁新邻居苏晓晓展开。林远毕业后在一家普通公司做设计，生活规律却有些平淡。他平时喜欢打游戏、看动画，偶尔接外包设计，也曾经写过小说，但因为工作和懒散逐渐搁置了许多兴趣。他看似随性、爱吐槽、不太主动，实际上细心温柔，会默默记住别人需要帮助的时刻。\n\n苏晓晓是新搬到林远隔壁的女生，年龄与林远相仿，在宠物医院做助理。她性格开朗，笑容明亮，做事利落，对动物很有责任心。她搬来第一天就敲门送饼干，很快和林远熟悉起来。她家有一只偏胖又调皮的橘猫“胖橘”，也正是因为带猫体检、洗澡、照顾宠物等日常事件，两人的关系逐渐升温。\n\n整体世界观没有超自然或幻想设定，而是以真实现代生活为基础，通过邻里相处、宠物、游戏、加班雨夜、生日礼物等普通事件，呈现一段从熟悉到心动、从日常到暧昧的都市恋爱故事。情绪基调以轻喜剧、治愈、温柔陪伴为主，适合展开为多章节恋爱互动剧情。','active','2026-05-31 20:20:23.289074'),(3,NULL,NULL,'2026-06-09 11:23:24.715613','1111','111',NULL,53,'11111','active','2026-06-09 11:23:24.715613');
/*!40000 ALTER TABLE `projects` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `story_bibles`
--

DROP TABLE IF EXISTS `story_bibles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `story_bibles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` varchar(255) DEFAULT NULL,
  `content` varchar(4000) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `entry_key` varchar(255) DEFAULT NULL,
  `project_id` bigint DEFAULT NULL,
  `trigger_keywords` varchar(1000) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `story_bibles`
--

LOCK TABLES `story_bibles` WRITE;
/*!40000 ALTER TABLE `story_bibles` DISABLE KEYS */;
/*!40000 ALTER TABLE `story_bibles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `avatar` varchar(255) DEFAULT NULL,
  `create_time` datetime(6) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `last_login_time` datetime(6) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `real_name` varchar(255) DEFAULT NULL,
  `role` enum('ADMIN','CUSTOMER') DEFAULT NULL,
  `status` enum('ACTIVE','DISABLED','LOCKED') DEFAULT NULL,
  `update_time` datetime(6) DEFAULT NULL,
  `username` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (53,NULL,'2026-05-24 20:30:01.795865','admin@example.com',NULL,'admin123','13800000000','系统管理员','ADMIN','ACTIVE','2026-05-24 20:30:01.795865','admin'),(54,NULL,'2026-05-24 20:30:01.821540','zhangsan@example.com',NULL,'123456','13800000001','张三','CUSTOMER','ACTIVE','2026-06-09 10:10:19.957875','zhangsan'),(55,NULL,'2026-05-24 20:30:01.822545','lisi@example.com',NULL,'123456','13800000002','李四','CUSTOMER','ACTIVE','2026-05-24 20:30:01.824106','lisi'),(56,NULL,'2026-05-24 20:30:01.825112','wangwu@example.com',NULL,'123456','13800000003','王五','CUSTOMER','ACTIVE','2026-05-24 20:30:01.825112','wangwu'),(57,NULL,'2026-05-24 20:30:01.826271','zhaoliu@example.com',NULL,'123456','13800000004','赵六','CUSTOMER','ACTIVE','2026-05-24 20:30:01.826271','zhaoliu'),(58,NULL,'2026-05-24 20:30:01.827429','sunqi@example.com',NULL,'123456','13800000005','孙七','CUSTOMER','ACTIVE','2026-05-24 20:30:01.827429','sunqi'),(59,NULL,'2026-05-24 20:30:01.828966','zhouba@example.com',NULL,'123456','13800000006','周八','CUSTOMER','ACTIVE','2026-05-24 20:30:01.828966','zhouba'),(60,NULL,'2026-05-24 20:30:01.829972','wujiu@example.com',NULL,'123456','13800000007','吴九','CUSTOMER','ACTIVE','2026-05-24 20:30:01.829972','wujiu'),(61,NULL,'2026-05-24 20:30:01.829972','zhengshi@example.com',NULL,'123456','13800000008','郑十','CUSTOMER','ACTIVE','2026-05-24 20:30:01.829972','zhengshi'),(62,NULL,'2026-05-24 20:30:01.832784','chenyi@example.com',NULL,'123456','13800000009','陈一','CUSTOMER','ACTIVE','2026-05-24 20:30:01.832784','chenyi'),(63,NULL,'2026-05-24 20:30:01.834097','weier@example.com',NULL,'123456','13800000010','卫二','CUSTOMER','ACTIVE','2026-05-24 20:30:01.834097','weier'),(64,NULL,'2026-05-24 20:30:01.835103','jiangsan@example.com',NULL,'123456','13800000011','蒋三','CUSTOMER','ACTIVE','2026-05-24 20:30:01.835103','jiangsan'),(65,NULL,'2026-05-24 20:30:01.836716','shensi@example.com',NULL,'123456','13800000012','沈四','CUSTOMER','ACTIVE','2026-05-24 20:30:01.836716','shensi'),(66,NULL,'2026-05-24 20:30:01.837227','hanwu@example.com',NULL,'123456','13800000013','韩五','CUSTOMER','ACTIVE','2026-05-24 20:30:01.837227','hanwu'),(67,NULL,'2026-05-24 20:30:01.838231','yangliu@example.com',NULL,'123456','13800000014','杨六','CUSTOMER','ACTIVE','2026-05-24 20:30:01.838231','yangliu'),(68,NULL,'2026-05-24 20:30:01.840231','zhuqing@example.com',NULL,'123456','13800000015','朱七','CUSTOMER','ACTIVE','2026-05-24 20:30:01.840231','zhuqing'),(69,NULL,'2026-05-24 20:30:01.841789','qinba@example.com',NULL,'123456','13800000016','秦八','CUSTOMER','ACTIVE','2026-05-24 20:30:01.841789','qinba'),(70,NULL,'2026-05-24 20:30:01.843469','youjiu@example.com',NULL,'123456','13800000017','尤九','CUSTOMER','ACTIVE','2026-05-24 20:30:01.843469','youjiu'),(71,NULL,'2026-05-24 20:30:01.844474','xushi@example.com',NULL,'123456','13800000018','许十','CUSTOMER','ACTIVE','2026-05-24 20:30:01.844474','xushi'),(72,NULL,'2026-05-24 20:30:01.845473','heyi@example.com',NULL,'123456','13800000019','何一','CUSTOMER','ACTIVE','2026-05-24 20:30:01.845473','heyi'),(73,NULL,'2026-05-24 20:30:01.846504','lver@example.com',NULL,'123456','13800000020','吕二','CUSTOMER','ACTIVE','2026-05-24 20:30:01.846504','lver'),(74,NULL,'2026-05-24 20:30:01.848758','shisan@example.com',NULL,'123456','13800000021','施三','CUSTOMER','ACTIVE','2026-05-24 20:30:01.848758','shisan'),(75,NULL,'2026-05-24 20:30:01.850268','zhangsi@example.com',NULL,'123456','13800000022','张四','CUSTOMER','ACTIVE','2026-05-24 20:30:01.850268','zhangsi'),(76,NULL,'2026-05-24 20:30:01.851272','kongwu@example.com',NULL,'123456','13800000023','孔五','CUSTOMER','ACTIVE','2026-05-24 20:30:01.851272','kongwu'),(77,NULL,'2026-05-24 20:30:01.853180','caoliu@example.com',NULL,'123456','13800000024','曹六','CUSTOMER','ACTIVE','2026-05-24 20:30:01.853180','caoliu'),(78,NULL,'2026-05-24 20:30:01.854246','yanqi@example.com',NULL,'123456','13800000025','严七','CUSTOMER','ACTIVE','2026-05-24 20:30:01.854246','yanqi'),(79,NULL,'2026-05-24 20:30:01.855251','huaba@example.com',NULL,'123456','13800000026','华八','CUSTOMER','ACTIVE','2026-05-24 20:30:01.855251','huaba'),(80,NULL,'2026-05-24 20:30:01.856339','jinjiu@example.com',NULL,'123456','13800000027','金九','CUSTOMER','ACTIVE','2026-05-24 20:30:01.856339','jinjiu'),(81,NULL,'2026-05-24 20:30:01.856876','weishi@example.com',NULL,'123456','13800000028','魏十','CUSTOMER','ACTIVE','2026-05-24 20:30:01.856876','weishi'),(82,NULL,'2026-05-24 20:30:01.858987','taoyi@example.com',NULL,'123456','13800000029','陶一','CUSTOMER','ACTIVE','2026-05-24 20:30:01.858987','taoyi'),(83,NULL,'2026-05-24 20:30:01.858987','qiuer@example.com',NULL,'123456','13800000030','戚二','CUSTOMER','ACTIVE','2026-05-24 20:30:01.858987','qiuer'),(84,NULL,'2026-05-24 20:30:01.861008','xiaosan@example.com',NULL,'123456','13800000031','肖三','CUSTOMER','ACTIVE','2026-05-24 20:30:01.861008','xiaosan'),(85,NULL,'2026-05-24 20:30:01.862553','chuansi@example.com',NULL,'123456','13800000032','楚四','CUSTOMER','ACTIVE','2026-05-24 20:30:01.862553','chuansi'),(86,NULL,'2026-05-24 20:30:01.863086','yuwu@example.com',NULL,'123456','13800000033','余五','CUSTOMER','ACTIVE','2026-05-24 20:30:01.863086','yuwu'),(87,NULL,'2026-05-24 20:30:01.865160','yuanliu@example.com',NULL,'123456','13800000034','袁六','CUSTOMER','ACTIVE','2026-05-24 20:30:01.865160','yuanliu'),(88,NULL,'2026-05-24 20:30:01.865732','duqi@example.com',NULL,'123456','13800000035','杜七','CUSTOMER','ACTIVE','2026-05-24 20:30:01.865732','duqi'),(89,NULL,'2026-05-24 20:30:01.866736','fuba@example.com',NULL,'123456','13800000036','傅八','CUSTOMER','ACTIVE','2026-05-24 20:30:01.866736','fuba'),(90,NULL,'2026-05-24 20:30:01.867923','shenjiu@example.com',NULL,'123456','13800000037','申九','CUSTOMER','ACTIVE','2026-05-24 20:30:01.867923','shenjiu'),(91,NULL,'2026-05-24 20:30:01.870000','cengshi@example.com',NULL,'123456','13800000038','曾十','CUSTOMER','ACTIVE','2026-05-24 20:30:01.870000','cengshi'),(92,NULL,'2026-05-24 20:30:01.870864','pengyi@example.com',NULL,'123456','13800000039','彭一','CUSTOMER','ACTIVE','2026-05-24 20:30:01.870864','pengyi'),(93,NULL,'2026-05-24 20:30:01.870864','luer@example.com',NULL,'123456','13800000040','陆二','CUSTOMER','ACTIVE','2026-05-24 20:30:01.870864','luer'),(94,NULL,'2026-05-24 20:30:01.872897','dongsan@example.com',NULL,'123456','13800000041','董三','CUSTOMER','ACTIVE','2026-05-24 20:30:01.872897','dongsan'),(95,NULL,'2026-05-24 20:30:01.874413','liangsi@example.com',NULL,'123456','13800000042','梁四','CUSTOMER','ACTIVE','2026-05-24 20:30:01.874413','liangsi'),(96,NULL,'2026-05-24 20:30:01.876031','zhongwu@example.com',NULL,'123456','13800000043','钟五','CUSTOMER','ACTIVE','2026-05-24 20:30:01.876031','zhongwu'),(97,NULL,'2026-05-24 20:30:01.877052','xueliu@example.com',NULL,'123456','13800000044','薛六','CUSTOMER','ACTIVE','2026-05-24 20:30:01.877052','xueliu'),(98,NULL,'2026-05-24 20:30:01.877052','yeqi@example.com',NULL,'123456','13800000045','叶七','CUSTOMER','ACTIVE','2026-05-24 20:30:01.877052','yeqi'),(99,NULL,'2026-05-24 20:30:01.878586','leba@example.com',NULL,'123456','13800000046','乐八','CUSTOMER','ACTIVE','2026-05-24 20:30:01.878586','leba'),(100,NULL,'2026-05-24 20:30:01.879592','yujiu@example.com',NULL,'123456','13800000047','于九','CUSTOMER','ACTIVE','2026-05-24 20:30:01.879592','yujiu'),(101,NULL,'2026-05-24 20:30:01.881096','dongshi@example.com',NULL,'123456','13800000048','董十','CUSTOMER','ACTIVE','2026-05-24 20:30:01.881096','dongshi'),(102,NULL,'2026-05-24 20:30:01.882101','fangyi@example.com',NULL,'123456','13800000049','方一','CUSTOMER','ACTIVE','2026-05-24 20:30:01.882101','fangyi'),(103,NULL,'2026-05-24 20:30:01.883635','tangsan@example.com',NULL,'123456','13800000050','唐三','CUSTOMER','ACTIVE','2026-05-24 20:30:01.883635','tangsan');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-22 14:03:24
