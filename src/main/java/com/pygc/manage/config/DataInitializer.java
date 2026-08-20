package com.pygc.manage.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pygc.manage.entity.City;
import com.pygc.manage.repository.CityRepository;
import com.pygc.manage.entity.TravelGuide;
import com.pygc.manage.repository.TravelGuideRepository;
import com.pygc.manage.domain.RouteStep;
import com.pygc.manage.entity.TravelRoute;
import com.pygc.manage.repository.TravelRouteRepository;
import com.pygc.manage.entity.ScenicSpot;
import com.pygc.manage.repository.ScenicSpotRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CityRepository cityRepository;
    private final ScenicSpotRepository scenicSpotRepository;
    private final TravelRouteRepository travelRouteRepository;
    private final TravelGuideRepository travelGuideRepository;
    private final ObjectMapper objectMapper;

    public DataInitializer(CityRepository cityRepository,
                           ScenicSpotRepository scenicSpotRepository,
                           TravelRouteRepository travelRouteRepository,
                           TravelGuideRepository travelGuideRepository,
                           ObjectMapper objectMapper) {
        this.cityRepository = cityRepository;
        this.scenicSpotRepository = scenicSpotRepository;
        this.travelRouteRepository = travelRouteRepository;
        this.travelGuideRepository = travelGuideRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (cityRepository.count() > 0) {
            fillMissingSpotInfo();
            return;
        }

        City pingyao = saveCity("pingyao", "平遥古城", "晋商文化与古城街巷代表城市。");
        City lijiang = saveCity("lijiang", "丽江古城", "适合慢游和街巷体验的古城。");
        City quanzhou = saveCity("quanzhou", "泉州古城", "寺院、老街与城市地标串联的海丝古城。");

        saveSpot(pingyao, "平遥古城墙", "必打卡", "古城核心地标，适合拍照、俯瞰城内街巷和步行游览。",
                "平遥古城核心区", "08:00-18:00", "¥0-125", "1-2小时", "摄影 / 亲子",
                "建议先看城墙外景，再进入古城街巷，傍晚光线更适合拍照。", 112.176432, 37.201583, 1,
                "/spots/pingyao-wall.jpeg");
        saveSpot(pingyao, "日升昌票号", "文化", "了解晋商票号历史的代表性景点，适合文化线游览。",
                "平遥古城内南大街", "08:30-18:00", "¥35", "1小时", "文化 / 研学",
                "适合搭配讲解服务一起看，重点关注票号制度与金融史。", 112.180123, 37.204566, 2,
                "/spots/rishengchang.jpeg");
        saveSpot(pingyao, "双林寺", "周边", "彩塑艺术名片，适合作为古城周边一日游的重要一站。",
                "平遥县境内", "08:00-17:30", "¥35", "1-2小时", "文化 / 拍照",
                "可安排在古城主线之后，和镇国寺串成周边半日线。", 112.126001, 37.151302, 3,
                "/spots/shuanglin-temple.jpeg");
        saveSpot(lijiang, "四方街", "必打卡", "丽江古城核心广场，适合初到游客建立游览方向感。",
                "丽江古城中心区", "全天", "免费", "1小时", "散步 / 休闲",
                "适合作为到达后的第一站，再向周边街巷分流。", 100.233026, 26.872108, 1,
                "/spots/lijiang-square.svg");
        saveSpot(quanzhou, "开元寺", "文化", "泉州古城代表性寺院之一，可与周边古街串联。",
                "鲤城区西街附近", "08:00-17:30", "免费", "1小时", "文化 / 研学",
                "建议与西街、钟楼等点位组合成步行路线。", 118.579756, 24.913805, 1,
                "/spots/quanzhou-kaiyuan.svg");

        saveRoute(pingyao, "半日经典线", "适合第一次来、时间紧的游客，先看最经典的古城面貌。",
                "3-4小时", "步行优先", "轻松", 4, List.of(
                        new RouteStep("平遥古城墙", "从城墙开始建立游览方向。"),
                        new RouteStep("县衙 / 票号", "感受古城的历史脉络。"),
                        new RouteStep("明清街", "体验古城主街区的商业氛围。")
                ), 1);
        saveRoute(pingyao, "一日深度线", "把古城内与周边代表景点连起来，适合全天安排。",
                "6-8小时", "古城 + 周边", "中等", 6, List.of(
                        new RouteStep("平遥古城墙", "上午先看全貌。"),
                        new RouteStep("日升昌票号", "补充晋商文化知识。"),
                        new RouteStep("双林寺", "下午前往周边景点。"),
                        new RouteStep("镇国寺", "回程前再看一处周边代表作。")
                ), 2);
        saveRoute(lijiang, "休闲轻松线", "以漫游为主，减少赶路，适合慢节奏体验。",
                "半天", "慢游", "轻松", 3, List.of(
                        new RouteStep("四方街", "先到中心区建立空间感。"),
                        new RouteStep("街巷漫游", "随走随拍，不必追点。"),
                        new RouteStep("餐饮 / 休息", "安排体验与休息节点。")
                ), 1);
        saveRoute(quanzhou, "泉州古城串联线", "把寺院、老街和城市地标串起来，适合步行游。",
                "1天", "步行 + 公交", "中等", 5, List.of(
                        new RouteStep("开元寺", "早上先看代表性古迹。"),
                        new RouteStep("西街", "体验泉州古街生活气息。"),
                        new RouteStep("钟楼", "作为中段换乘点。")
                ), 1);

        saveGuide(pingyao, "平遥古城出行建议", "建议把古城内步行游览和周边自驾/包车分开安排。", "交通", "停车,步行,换乘", 1);
        saveGuide(pingyao, "餐饮与住宿提示", "优先推荐古城外停车后步行进入，住宿根据停留时长选择。", "生活", "餐饮,住宿,停车", 2);
        saveGuide(pingyao, "最佳游览时段", "春秋更舒适，傍晚适合拍照，夜游适合延长停留时长。", "季节", "春秋,夜景,拍照", 3);
        saveGuide(lijiang, "丽江古城避坑提示", "古城较大，建议先确定中心点位，减少迷路和绕路。", "须知", "动线,中心点,步行", 1);
        saveGuide(quanzhou, "泉州古城步行路线", "开元寺、西街、钟楼适合连起来看，步行体验更完整。", "路线", "步行,古街,寺院", 1);
        fillMissingSpotInfo();
    }

    private City saveCity(String code, String name, String summary) {
        City city = new City();
        city.setCode(code);
        city.setName(name);
        city.setSummary(summary);
        city.setPublished(true);
        return cityRepository.save(city);
    }

    private void saveSpot(City city, String name, String category, String intro, String address,
                          String openTime, String ticket, String duration, String bestFor,
                          String playTips, double longitude, double latitude, int sortOrder,
                          String coverUrl) {
        ScenicSpot spot = new ScenicSpot();
        spot.setCity(city);
        spot.setName(name);
        spot.setCategory(category);
        spot.setIntro(intro);
        spot.setAddress(address);
        spot.setOpenTime(openTime);
        spot.setTicket(ticket);
        spot.setDuration(duration);
        spot.setBestFor(bestFor);
        spot.setPlayTips(playTips);
        spot.setLongitude(BigDecimal.valueOf(longitude));
        spot.setLatitude(BigDecimal.valueOf(latitude));
        spot.setCoverUrl(coverUrl);
        spot.setSortOrder(sortOrder);
        scenicSpotRepository.save(spot);
    }

    private void fillMissingSpotInfo() {
        Map<String, String[]> spotInfo = Map.of(
                "平遥古城墙", new String[] {
                        "/spots/pingyao-wall.jpeg",
                        "/spots/pingyao-wall.jpeg",
                        "古城内建议步行或乘坐景区观光车，城外可从迎薰门、下西门等入口进入。",
                        "旺季建议提前查看景区公告，联票类门票按当日实际政策为准。",
                        "0354-5680205",
                        "古城外停车后步行进入，节假日建议选择外围停车场再换乘。",
                        "2026-08-20"
                },
                "日升昌票号", new String[] {
                        "/spots/rishengchang.jpeg",
                        "/spots/rishengchang.jpeg",
                        "位于古城内南大街，适合从古城墙、县衙步行串联游览。",
                        "建议购买前确认是否包含在古城通票内，讲解服务以现场为准。",
                        "0354-5683261",
                        "古城内不建议自驾进入，可停在古城外公共停车场后步行。",
                        "2026-08-20"
                },
                "双林寺", new String[] {
                        "/spots/shuanglin-temple.jpeg",
                        "/spots/shuanglin-temple.jpeg",
                        "位于平遥古城外，建议自驾、打车或包车前往，可与镇国寺组合半日线。",
                        "彩塑参观请留意馆内保护要求，开放时间和票价以景区公告为准。",
                        "0354-5779023",
                        "景区附近可停车，旅游旺季建议预留到达和排队时间。",
                        "2026-08-20"
                },
                "四方街", new String[] {
                        "/spots/lijiang-square.svg",
                        "/spots/lijiang-square.svg",
                        "古城核心区步行到达更方便，建议以四方街作为集合和分流点。",
                        "开放街区通常无需预约，夜间人流较大，注意错峰。",
                        "0888-5111118",
                        "古城周边停车后步行进入，核心街区不适合自驾穿行。",
                        "2026-08-20"
                },
                "开元寺", new String[] {
                        "/spots/quanzhou-kaiyuan.svg",
                        "/spots/quanzhou-kaiyuan.svg",
                        "可与西街、钟楼步行串联，公交和网约车到西街周边后步行进入。",
                        "寺院参观请遵守现场秩序，节假日建议错峰到达。",
                        "0595-22383285",
                        "西街周边停车紧张，建议公共交通或外围停车后步行。",
                        "2026-08-20"
                }
        );
        scenicSpotRepository.findAll().forEach(spot -> {
            String[] info = spotInfo.get(spot.getName());
            if (info != null) {
                if (spot.getCoverUrl() == null || spot.getCoverUrl().isBlank()) {
                    spot.setCoverUrl(info[0]);
                }
                if (spot.getGalleryUrls() == null || spot.getGalleryUrls().isBlank()) {
                    spot.setGalleryUrls(info[1]);
                }
                if (spot.getTrafficInfo() == null || spot.getTrafficInfo().isBlank()) {
                    spot.setTrafficInfo(info[2]);
                }
                if (spot.getReservationNotice() == null || spot.getReservationNotice().isBlank()) {
                    spot.setReservationNotice(info[3]);
                }
                if (spot.getOfficialPhone() == null || spot.getOfficialPhone().isBlank()) {
                    spot.setOfficialPhone(info[4]);
                }
                if (spot.getParkingInfo() == null || spot.getParkingInfo().isBlank()) {
                    spot.setParkingInfo(info[5]);
                }
                if (spot.getDataUpdatedAt() == null || spot.getDataUpdatedAt().isBlank()) {
                    spot.setDataUpdatedAt(info[6]);
                }
                scenicSpotRepository.save(spot);
            }
        });
    }

    private void saveRoute(City city, String title, String summary, String duration, String mode,
                           String difficulty, int coverCount, List<RouteStep> steps, int sortOrder) throws Exception {
        TravelRoute route = new TravelRoute();
        route.setCity(city);
        route.setTitle(title);
        route.setSummary(summary);
        route.setDuration(duration);
        route.setMode(mode);
        route.setDifficulty(difficulty);
        route.setCoverCount(coverCount);
        route.setStepsJson(objectMapper.writeValueAsString(steps));
        route.setSortOrder(sortOrder);
        travelRouteRepository.save(route);
    }

    private void saveGuide(City city, String title, String summary, String type, String tags, int sortOrder) {
        TravelGuide guide = new TravelGuide();
        guide.setCity(city);
        guide.setTitle(title);
        guide.setSummary(summary);
        guide.setType(type);
        guide.setTags(tags);
        guide.setSortOrder(sortOrder);
        travelGuideRepository.save(guide);
    }
}
