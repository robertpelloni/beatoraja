package bms.player.beatoraja.select;

import static bms.player.beatoraja.skin.SkinProperty.*;
import static bms.player.beatoraja.SystemSoundManager.SoundType.*;

import java.nio.file.*;
import java.util.logging.Logger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.*;

import bms.model.Mode;
import bms.player.beatoraja.*;
import bms.player.beatoraja.ScoreDatabaseAccessor.ScoreDataCollector;
import bms.player.beatoraja.input.BMSPlayerInputProcessor;
import bms.player.beatoraja.input.KeyCommand;
import bms.player.beatoraja.input.KeyBoardInputProcesseor.ControlKeys;
import bms.player.beatoraja.ir.*;
import bms.player.beatoraja.select.bar.*;
import bms.player.beatoraja.skin.SkinType;
import bms.player.beatoraja.skin.property.EventFactory.EventType;
import bms.player.beatoraja.song.SongData;
import bms.player.beatoraja.song.SongDatabaseAccessor;
import bms.player.beatoraja.arena.ArenaManager;

/**
 * 選曲部分。 楽曲一覧とカーソルが指す楽曲のステータスを表示し、選択した楽曲を 曲決定部分に渡す。
 *
 * @author exch
 */
public final class MusicSelector extends MainState implements ArenaManager.ArenaListener {

	// TODO　ミラーランダム段位のスコア表示

	private int selectedreplay;
	private boolean ignoreSelectionEvent = false;

	/**
	 * 楽曲DBアクセサ
	 */
	private SongDatabaseAccessor songdb;

	public static final Mode[] MODE = { null, Mode.BEAT_7K, Mode.BEAT_14K, Mode.POPN_9K, Mode.BEAT_5K, Mode.BEAT_10K, Mode.KEYBOARD_24K, Mode.KEYBOARD_24K_DOUBLE };

	/**
	 * 保存可能な最大リプレイ数
	 */
	public static final int REPLAY = 4;

	private PlayerConfig config;

	/**
	 * 楽曲プレビュー処理
	 */
	private PreviewMusicProcessor preview;

	/**
	 * 楽曲バー描画用
	 */
	private BarRenderer bar;
	
	private final BarManager manager = new BarManager(this);
	
	private MusicSelectInputProcessor musicinput;

	private SearchTextField search;
	private ArenaLobby arenaLobby;

	/**
	 * 楽曲が選択されてからbmsを読み込むまでの時間(ms)
	 */
	private final int notesGraphDuration = 350;
	/**
	 * 楽曲が選択されてからプレビュー曲を再生するまでの時間(ms)
	 */
	private final int previewDuration = 400;
	
	private final int rankingDuration = 5000;
	private final int rankingReloadDuration = 10 * 60 * 1000;
	
	private long currentRankingDuration = -1;

	private boolean showNoteGraph = false;

	private ScoreDataCache scorecache;
	private ScoreDataCache rivalcache;
	
	private RankingData currentir;
	/**
	 * ランキング表示位置
	 */
	protected int rankingOffset = 0;

	private PlayerInformation rival;
	
	private int panelstate;

	private BMSPlayerMode play = null;

	private SongData playedsong = null;
	private CourseData playedcourse = null;

	private PixmapResourcePool banners;

	private PixmapResourcePool stagefiles;

	public MusicSelector(MainController main, boolean songUpdated) {
		super(main);
		this.config = main.getPlayerResource().getPlayerConfig();

		songdb = main.getSongDatabase();

		final PlayDataAccessor pda = main.getPlayDataAccessor();

		scorecache = new ScoreDataCache() {

			protected ScoreData readScoreDatasFromSource(SongData song, int lnmode) {
				return pda.readScoreData(song.getSha256(), song.hasUndefinedLongNote(), lnmode);
			}


			protected void readScoreDatasFromSource(ScoreDataCollector collector, SongData[] songs, int lnmode) {
				pda.readScoreDatas(collector, songs, lnmode);
			}
		};
		
		bar = new BarRenderer(this, manager);
		banners = new PixmapResourcePool(64);
		stagefiles = new PixmapResourcePool(64);
		musicinput = new MusicSelectInputProcessor(this);

		if (!songUpdated && main.getPlayerResource().getConfig().isUpdatesong()) {
			main.updateSong(null);
		}
	}
	
	public void setRival(PlayerInformation rival) {
		final RivalDataAccessor rivals = main.getRivalDataAccessor();
		final int index = IntStream.range(0, rivals.getRivalCount()).filter(i -> rival == rivals.getRivalInformation(i)).findFirst().orElse(-1);
		this.rival = index != -1 ? rivals.getRivalInformation(index) : null;
		rivalcache = index != -1 ? rivals.getRivalScoreDataCache(index) : null;
		manager.updateBar();
		Logger.getGlobal().info("Rival変更:" + (rival != null ? rival.getName() : "なし"));
	}

	public PlayerInformation getRival() {
		return rival;
	}

	public ScoreDataCache getScoreDataCache() {
		return scorecache;
	}

	public ScoreDataCache getRivalScoreDataCache() {
		return rivalcache;
	}

	public void create() {
		main.getSoundManager().shuffle();

		play = null;
		showNoteGraph = false;
		resource.setPlayerData(main.getPlayDataAccessor().readPlayerData());
		if (playedsong != null) {
			scorecache.update(playedsong, config.getLnmode());
			playedsong = null;
		}
		if (playedcourse != null) {
			for (SongData sd : playedcourse.getSong()) {
				scorecache.update(sd, config.getLnmode());
			}
			playedcourse = null;
		}

		preview = new PreviewMusicProcessor(main.getAudioProcessor(), resource.getConfig());
		preview.setDefault(getSound(SELECT));

		final BMSPlayerInputProcessor input = main.getInputProcessor();
		PlayModeConfig pc = (config.getMusicselectinput() == 0 ? config.getMode7()
				: (config.getMusicselectinput() == 1 ? config.getMode9() : config.getMode14()));
		input.setKeyboardConfig(pc.getKeyboardConfig());
		input.setControllerConfig(pc.getController());
		input.setMidiConfig(pc.getMidiConfig());
		manager.updateBar();

		loadSkin(SkinType.MUSIC_SELECT);

		final ArenaManager createArena = main.getArenaManager();
		if (createArena != null) {
			createArena.addListener(this);
		}

		// search text field
		Rectangle searchRegion = ((MusicSelectSkin) getSkin()).getSearchTextRegion();
		if (searchRegion != null && (getStage() == null ||
				(search != null && !searchRegion.equals(search.getSearchBounds())))) {
			if(search != null) {
				search.dispose();
			}
			search = new SearchTextField(this, resource.getConfig().getResolution());
			setStage(search);
		}

	}

	public void prepare() {
		preview.start(null);
	}

	public void render() {
		final Bar current = manager.getSelected();
        if(timer.getNowTime() > getSkin().getInput()){
        	timer.switchTimer(TIMER_STARTINPUT, true);
        }
		if(timer.getNowTime(TIMER_SONGBAR_CHANGE) < 0) {
			timer.setTimerOn(TIMER_SONGBAR_CHANGE);
		}
		// draw song information
		resource.setSongdata(current instanceof SongBar ? ((SongBar) current).getSongData() : null);
		resource.setCourseData(current instanceof GradeBar ? ((GradeBar) current).getCourseData() : null);

		// preview music
		if (current instanceof SongBar && resource.getConfig().getSongPreview() != bms.player.beatoraja.Config.SongPreview.NONE) {
			final SongData song = resource.getSongdata();
			if (song != preview.getSongData() && timer.getNowTime() > timer.getTimer(TIMER_SONGBAR_CHANGE) + previewDuration
					&& play == null) {
				this.preview.start(song);
			}
		}

		// read bms information
		if (timer.getNowTime() > timer.getTimer(TIMER_SONGBAR_CHANGE) + notesGraphDuration && !showNoteGraph && play == null) {
			if (current instanceof SongBar && ((SongBar) current).existsSong()) {
				SongData song = resource.getSongdata();
				new Thread(() ->  {
					song.setBMSModel(resource.loadBMSModel(Paths.get(((SongBar) current).getSongData().getPath()),
							config.getLnmode()));
				}).start();;
			}
			showNoteGraph = true;
		}
		// get ir ranking
		if (currentRankingDuration != -1 && timer.getNowTime() > timer.getTimer(TIMER_SONGBAR_CHANGE) + currentRankingDuration) {
			currentRankingDuration = -1;
			if (current instanceof SongBar && ((SongBar) current).existsSong() && play == null) {
				SongData song = ((SongBar) current).getSongData();
				RankingData irc = main.getRankingDataCache().get(song, config.getLnmode());
				if(irc == null) {
					irc = new RankingData();
					main.getRankingDataCache().put(song, config.getLnmode(), irc);
				}
				irc.load(this, song);
	            currentir = irc;
			}				
			if (current instanceof GradeBar && ((GradeBar) current).existsAllSongs() && play == null) {
				CourseData course = ((GradeBar) current).getCourseData();
				RankingData irc = null;
				if(irc == null) {
					irc = new RankingData();
					//////main.getRankingDataCache().put(course, config.getLnmode(), irc);
				}
				irc.load(this, course);
	            currentir = irc;
			}				
		}
		final int irstate = currentir != null ? currentir.getState() : -1;
		timer.switchTimer(TIMER_IR_CONNECT_BEGIN, irstate == RankingData.ACCESS);
		timer.switchTimer(TIMER_IR_CONNECT_SUCCESS, irstate == RankingData.FINISH);
		timer.switchTimer(TIMER_IR_CONNECT_FAIL, irstate == RankingData.FAIL);

		if (play != null) {
			if (current instanceof SongBar) {
				SongData song = ((SongBar) current).getSongData();
				if (((SongBar) current).existsSong()) {
					readChart(song, current);					
				} else if (song.getIpfs() != null && main.getMusicDownloadProcessor() != null
						&& main.getMusicDownloadProcessor().isAlive()) {
					execute(MusicSelectCommand.DOWNLOAD_IPFS);
				} else if (false && song.getUrl() != null && (song.getUrl().toLowerCase().endsWith(".zip") || song.getUrl().toLowerCase().endsWith(".rar") || song.getUrl().toLowerCase().endsWith(".7z") || song.getUrl().toLowerCase().endsWith(".tar") || song.getUrl().toLowerCase().endsWith(".tar.gz"))) {
					//main.getCrawler().start(song);
				} else {
	                executeEvent(EventType.open_download_site);
				}
			} else if (current instanceof ExecutableBar) {
				readChart(((ExecutableBar) current).getSongData(), current);					
			}else if (current instanceof GradeBar) {
				if (play.mode == BMSPlayerMode.Mode.PRACTICE) {
					play = BMSPlayerMode.PLAY;
				}
				readCourse(play);
			} else if (current instanceof RandomCourseBar) {
				if (play.mode == BMSPlayerMode.Mode.PRACTICE) {
					play = BMSPlayerMode.PLAY;
				}
				readRandomCourse(play);
			} else if (current instanceof DirectoryBar) {
				if(play.mode == BMSPlayerMode.Mode.AUTOPLAY) {
					final Path[] paths = Stream.of(((DirectoryBar) current).getChildren())
						.filter(bar -> (bar instanceof SongBar && ((SongBar) bar).getSongData() != null && ((SongBar) bar).getSongData().getPath() != null))
						.map(bar -> Paths.get(((SongBar) bar).getSongData().getPath())).toArray(Path[]::new);
					if(paths.length > 0) {
						resource.clear();
						resource.setAutoPlaySongs(paths, false);
						if(resource.nextSong()) {
							main.changeState(bms.player.beatoraja.MainController.STATE_DECIDE);
						}
					}
				}
			}
			play = null;
		}
	}

	public void input() {
		final BMSPlayerInputProcessor input = main.getInputProcessor();

		if (input.getNumberState()[6]) {
			main.changeState(bms.player.beatoraja.MainController.STATE_CONFIG);
		} else if (input.getNumberState()[7]) {
			main.changeState(bms.player.beatoraja.MainController.STATE_SKIN_SELECT);
		} else if (input.getNumberState()[8]) {
			if (getStage() == arenaLobby) {
				closeArenaLobby();
			} else {
				openArenaLobby();
			}
		}

		musicinput.input();
	}

	public void openArenaLobby() {
		if (arenaLobby == null) {
			arenaLobby = new ArenaLobby(this);
		}
		setStage(arenaLobby);
	}

	public void closeArenaLobby() {
		if (getStage() == arenaLobby) {
			setStage(search);
		}
	}

	public void shutdown() {
		final ArenaManager shutdownArena = main.getArenaManager();
		if (shutdownArena != null) {
			shutdownArena.removeListener(this);
		}
		preview.stop();
		if (search != null) {
			search.unfocus(this);
		}
		banners.disposeOld();
		stagefiles.disposeOld();
	}
	
	public void select(Bar current) {
		if (current instanceof DirectoryBar dirbar) {
			if (manager.updateBar(dirbar)) {
				play(FOLDER_OPEN);
			}
			execute(MusicSelectCommand.RESET_REPLAY);
		} else {
			play = BMSPlayerMode.PLAY;
		}
	}

	public int getSelectedReplay() {
		return  selectedreplay;
	}

	public void setSelectedReplay(int index) {
		selectedreplay = index;
	}

	public void execute(MusicSelectCommand command) {
		command.function.accept(this);
	}

	private void readChart(SongData song, Bar current) {
		resource.clear();
		if (resource.setBMSFile(Paths.get(song.getPath()), play)) {
			// TODO 表名、フォルダ名をPlayerResource上でも重複実施している
			final Queue<DirectoryBar> dir = manager.getDirectory();
			if(dir.size > 0 && !(dir.last() instanceof SameFolderBar)) {
				Array<String> urls = new Array<String>(resource.getConfig().getTableURL());

				boolean isdtable = false;
				for (DirectoryBar bar : dir) {
					if (bar instanceof TableBar) {
						String currenturl = ((TableBar) bar).getUrl();
						if (currenturl != null && urls.contains(currenturl, false)) {
							isdtable = true;
							resource.setTablename(bar.getTitle());
						}
					}
					if (bar instanceof HashBar && isdtable) {
						resource.setTablelevel(bar.getTitle());
						break;
					}
				}
			}
			
			if(main.getIRConnection() != null && currentir == null) {
				currentir = new RankingData();
				//////main.getRankingDataCache().put(song, config.getLnmode(), currentir);
			}
			resource.setRankingData(currentir);
			ScoreData rival = current.getRivalScore();
			resource.setRivalScoreData(rival);
			ReplayData chartOption = null;
			ReplayData replay;
			switch(ChartReplicationMode.get(config.getChartReplicationMode())) {
			case NONE:
				// TODO 通常オプションもここに入れて渡す？
				break;
			case RIVALCHART:
				if(rival != null) {
					chartOption = new ReplayData();
					chartOption.randomoption = rival.getOption() % 10;
					chartOption.randomoption2 = (rival.getOption() / 10) % 10;
					chartOption.doubleoption = rival.getOption() / 100;
					chartOption.randomoptionseed = rival.getSeed() % (65536 * 256);
					chartOption.randomoption2seed = rival.getSeed() / (65536 * 256);
//					chartOption.rand = rival.getRandom();
				}
				break;
			case RIVALOPTION:
				if(rival != null) {
					chartOption = new ReplayData();
					chartOption.randomoption = rival.getOption() % 10;
					chartOption.randomoption2 = (rival.getOption() / 10) % 10;
					chartOption.doubleoption = rival.getOption() / 100;
				}
				break;							
			case REPLAYCHART:
				replay = main.getPlayDataAccessor().readReplayData(resource.getBMSModel(), config.getLnmode(), play.id);
				if (replay != null) {
					chartOption = new ReplayData();
					chartOption.randomoption = replay.randomoption;
					chartOption.randomoptionseed = replay.randomoptionseed;
					chartOption.randomoption2 = replay.randomoption2;
					chartOption.randomoption2seed = replay.randomoption2seed;
					chartOption.doubleoption = replay.doubleoption;
					chartOption.rand = replay.rand;
				}
				break;
			case REPLAYOPTION:
				replay = main.getPlayDataAccessor().readReplayData(resource.getBMSModel(), config.getLnmode(), play.id);
				if (replay != null) {
					chartOption = new ReplayData();
					chartOption.randomoption = replay.randomoption;
					chartOption.randomoption2 = replay.randomoption2;
					chartOption.doubleoption = replay.doubleoption;
				}
				break;
			}
			resource.setChartOption(chartOption);
			
			playedsong = song;
			main.changeState(bms.player.beatoraja.MainController.STATE_DECIDE);
		} else {
			main.getMessageRenderer().addMessage("Failed to loading BMS : Song not found, or Song has error", 1200, Color.RED, 1);
		}
	}
	
	private void readCourse(BMSPlayerMode mode) {
		final GradeBar gradeBar = (GradeBar) manager.getSelected();
		if (!gradeBar.existsAllSongs()) {
			Logger.getGlobal().info("段位の楽曲が揃っていません");
			return;
		}

		if (!_readCourse(mode, gradeBar)) {
			main.getMessageRenderer().addMessage("Failed to loading Course : Some of songs not found", 1200, Color.RED, 1);
			Logger.getGlobal().info("段位の楽曲が揃っていません");
		}
	}

	private void readRandomCourse(BMSPlayerMode mode) {
		final RandomCourseBar randomCourseBar = (RandomCourseBar) manager.getSelected();
		if (!randomCourseBar.existsAllSongs()) {
			Logger.getGlobal().info("ランダムコースの楽曲が揃っていません");
			return;
		}

		randomCourseBar.getCourseData().lotterySongDatas(main);
		final GradeBar gradeBar = new GradeBar(randomCourseBar.getCourseData().createCourseData());
		if (!gradeBar.existsAllSongs()) {
			main.getMessageRenderer().addMessage("Failed to loading Random Course : Some of songs not found", 1200, Color.RED, 1);
			Logger.getGlobal().info("ランダムコースの楽曲が揃っていません");
			return;
		}

		if (_readCourse(mode, gradeBar)) {
			manager.addRandomCourse(gradeBar, manager.getDirectoryString());
			manager.updateBar();
			manager.setSelected(gradeBar);
		} else {
			main.getMessageRenderer().addMessage("Failed to loading Random Course : Some of songs not found", 1200, Color.RED, 1);
			Logger.getGlobal().info("ランダムコースの楽曲が揃っていません");
		}
	}

	private boolean _readCourse(BMSPlayerMode mode, GradeBar gradeBar) {
		resource.clear();
		final SongData[] songs = gradeBar.getSongDatas();
		final Path[] files = Stream.of(songs).map(song -> Paths.get(song.getPath())).toArray(Path[]::new);
		if (resource.setCourseBMSFiles(files)) {
			if (mode.mode == BMSPlayerMode.Mode.PLAY || mode.mode == BMSPlayerMode.Mode.AUTOPLAY) {
				for (CourseData.CourseDataConstraint constraint : gradeBar.getCourseData().getConstraint()) {
					switch (constraint) {
						case CLASS:
							config.setRandom(0);
							config.setRandom2(0);
							config.setDoubleoption(0);
							break;
						case MIRROR:
							if (config.getRandom() == 1) {
								config.setRandom2(1);
								config.setDoubleoption(1);
							} else {
								config.setRandom(0);
								config.setRandom2(0);
								config.setDoubleoption(0);
							}
							break;
						case RANDOM:
							if (config.getRandom() > 5) {
								config.setRandom(0);
							}
							if (config.getRandom2() > 5) {
								config.setRandom2(0);
							}
							break;
						case LN:
							config.setLnmode(0);
							break;
						case CN:
							config.setLnmode(1);
							break;
						case HCN:
							config.setLnmode(2);
							break;
						default:
							break;
					}
				}
			}
			gradeBar.getCourseData().setSong(resource.getCourseBMSModels());
			resource.setCourseData(gradeBar.getCourseData());
			resource.setBMSFile(files[0], mode);
			playedcourse = gradeBar.getCourseData();

			if(main.getIRConnection() != null && currentir == null) {
				currentir = new RankingData();
				//////main.getRankingDataCache().put(gradeBar.getCourseData(), config.getLnmode(), currentir);
			}
			
			RankingData songrank = null;
			if(main.getIRConnection() != null && songrank == null) {
				songrank = new RankingData();
				//////main.getRankingDataCache().put(songs[0], config.getLnmode(), songrank);
			}
			resource.setRankingData(songrank);
			resource.setRivalScoreData(null);
			resource.setChartOption(null);

			main.changeState(bms.player.beatoraja.MainController.STATE_DECIDE);
			return true;
		}
		return false;
	}

	public int getSort() {
		return config.getSort();
	}

	public void setSort(int sort) {
		config.setSort(sort);
		config.setSortid(BarSorter.defaultSorter[sort].name());
	}

	public void dispose() {
		super.dispose();
		bar.dispose();
		banners.dispose();
		stagefiles.dispose();
		if (search != null) {
			search.dispose();
			search = null;
		}
		if (arenaLobby != null) {
			arenaLobby.dispose();
			arenaLobby = null;
		}
	}

	public int getPanelState() {
		return panelstate;
	}

	public void setPanelState(int panelstate) {
		if (this.panelstate != panelstate) {
			if (this.panelstate != 0) {
				timer.setTimerOn(TIMER_PANEL1_OFF + this.panelstate - 1);
				timer.setTimerOff(TIMER_PANEL1_ON + this.panelstate - 1);
			}
			if (panelstate != 0) {
				timer.setTimerOn(TIMER_PANEL1_ON + panelstate - 1);
				timer.setTimerOff(TIMER_PANEL1_OFF + panelstate - 1);
			}
		}
		this.panelstate = panelstate;
	}

	public SongDatabaseAccessor getSongDatabase() {
		return songdb;
	}

	public boolean existsConstraint(CourseData.CourseDataConstraint constraint) {
		CourseData.CourseDataConstraint[] cons;
		if ((manager.getSelected() instanceof GradeBar)) {
			cons = ((GradeBar) manager.getSelected()).getCourseData().getConstraint();
		} else if (manager.getSelected() instanceof RandomCourseBar) {
			cons = ((RandomCourseBar) manager.getSelected()).getCourseData().getConstraint();
		} else {
			return false;
		}

		for (CourseData.CourseDataConstraint con : cons) {
			if(con == constraint) {
				return true;
			}
		}
		return false;
	}

	public Bar getSelectedBar() {
		return manager.getSelected();
	}

	public BarRenderer getBarRender() {
		return bar;
	}

	public BarManager getBarManager() {
		return manager;
	}

	public PixmapResourcePool getBannerResource() {
		return banners;
	}
	public PixmapResourcePool getStagefileResource() {
		return stagefiles;
	}

	public void selectSongByHash(String hash) {
		Bar[] bars = manager.getBars();
		for (Bar bar : bars) {
			if (bar instanceof SongBar) {
				SongData sd = ((SongBar) bar).getSongData();
				if (sd != null && hash.equals(sd.getSha256())) {
					ignoreSelectionEvent = true;
					manager.setSelected(bar);
					ignoreSelectionEvent = false;
					return;
				}
			}
		}
	}

	public void selectedBarMoved() {
		if (!ignoreSelectionEvent) {
			Bar current = manager.getSelected();
			if (current instanceof SongBar) {
				SongData song = ((SongBar) current).getSongData();
				// if (song != null) {
				// 	//main.getArenaManager().selectSong(song.getSha256());
				// }
			}
		}

		execute(MusicSelectCommand.RESET_REPLAY);
		loadSelectedSongImages();

		timer.setTimerOn(TIMER_SONGBAR_CHANGE);
		if(preview.getSongData() != null && (!(manager.getSelected() instanceof SongBar) ||
				((SongBar) manager.getSelected()).getSongData().getFolder().equals(preview.getSongData().getFolder()) == false))
		preview.start(null);
		showNoteGraph = false;

		final Bar current = manager.getSelected();
		if(main.getIRConnection() != null) {
			if(current instanceof SongBar && ((SongBar) current).existsSong()) {
				currentir = null;
				currentRankingDuration = (currentir != null ? Math.max(rankingReloadDuration - (System.currentTimeMillis() - currentir.getLastUpdateTime()) ,0) : 0) + rankingDuration;
			} else if(current instanceof GradeBar && ((GradeBar) current).existsAllSongs()) {
				currentir = null;
				currentRankingDuration = (currentir != null ? Math.max(rankingReloadDuration - (System.currentTimeMillis() - currentir.getLastUpdateTime()) ,0) : 0) + rankingDuration;
			} else {
				currentir = null;
				currentRankingDuration = -1;			
			}
		} else {
			currentir = null;
			currentRankingDuration = -1;			
		}

		if (current instanceof SongBar && ((SongBar) current).existsSong()) {
			// Arena song-select broadcast: safe when offline (ArenaManager.sendSongSelect
			// stores locally and only sends when a client is connected).
			final ArenaManager arena = main.getArenaManager();
			final SongData songData = ((SongBar) current).getSongData();
			if (arena != null && songData != null && songData.getSha256() != null) {
				arena.sendSongSelect(songData.getSha256());
			}
		}
	}


	public void onSongSelected(String songHash) {
		if (songHash == null || songHash.isEmpty()) {
			Gdx.app.postRunnable(() -> main.getMessageRenderer().addMessage("Host selected a song not in current list", 3000, Color.YELLOW, 0));
			return;
		}
		Gdx.app.postRunnable(() -> {
            Bar[] bars = manager.currentsongs;
            if (bars != null) {
                for (Bar bar : bars) {
                    if (bar instanceof SongBar && ((SongBar) bar).getSongData() != null) {
                        String h = ((SongBar) bar).getSongData().getSha256();
                        if (h != null && h.equals(songHash)) {
                            manager.setSelected(bar);
                            return;
                        }
                    }
                }
            }
            main.getMessageRenderer().addMessage("Host selected a song not in current list", 3000, Color.YELLOW, 0);
        });
	}


	public void onStartGame() {
		Gdx.app.postRunnable(() -> {
			Bar current = manager.getSelected();
			if (current instanceof SongBar && ((SongBar) current).existsSong()) {
                String currentHash = ((SongBar) current).getSongData().getSha256();
				// Host-song truthfulness guard: compare against the arena session hash
				// when one exists; offline (no arena/hash) the guard is skipped, as before.
				String targetHash = null;
				final ArenaManager arena = main.getArenaManager();
				if (arena != null) {
					targetHash = arena.getCurrentSongHash();
				}

                if (targetHash != null && !targetHash.equals(currentHash)) {
                    main.getMessageRenderer().addMessage("Cannot start: Song mismatch with Host!", 3000, Color.RED, 0);
                    return;
                }
				main.getMessageRenderer().addMessage("Host started game!", 3000, Color.GREEN, 0);
				selectSong(BMSPlayerMode.PLAY);
			}
		});
	}

	public void loadSelectedSongImages() {
		// banner
		// stagefile
		final Bar current = manager.getSelected();
		resource.getBMSResource().setBanner(
				current instanceof SongBar ? ((SongBar) current).getBanner() : null);
		resource.getBMSResource().setStagefile(
				current instanceof SongBar ? ((SongBar) current).getStagefile() : null);
	}

	public void selectSong(BMSPlayerMode mode) {
		play = mode;
	}

	public PlayConfig getSelectedBarPlayConfig() {
		Bar current = manager.getSelected();
		PlayConfig pc = null;
		if (current instanceof SongBar && ((SongBar)current).existsSong()) {
			SongBar song = (SongBar) current;
			pc = main.getPlayerConfig().getPlayConfig(song.getSongData().getMode()).getPlayconfig();
		} else if(current instanceof GradeBar && ((GradeBar)current).existsAllSongs()) {
			GradeBar grade = (GradeBar)current;
			for(SongData song : grade.getSongDatas()) {
				PlayConfig pc2 = main.getPlayerConfig().getPlayConfig(song.getMode()).getPlayconfig();
				if(pc == null) {
					pc = pc2;
				}
				if(pc != pc2) {
					pc = null;
					break;
				}
			}
		} else {
			pc = main.getPlayerConfig().getPlayConfig(config.getMode()).getPlayconfig();
		}
		return pc;
	}
	
	public RankingData getCurrentRankingData() {
		return currentir;
	}
	
	public long getCurrentRankingDuration() {
		return currentRankingDuration;
	}
	
	public int getRankingOffset() {
		return rankingOffset;
	}
	
	public float getRankingPosition() {
		final int rankingMax = currentir != null ? Math.max(1, currentir.getTotalPlayer()) : 1;
		return (float)rankingOffset / rankingMax;		
	}
	
	public void setRankingPosition(float value) {
		if (value >= 0 && value < 1) {
			final int rankingMax = currentir != null ? Math.max(1, currentir.getTotalPlayer()) : 1;
			rankingOffset = (int) (rankingMax * value);
		}
	}

	public enum ChartReplicationMode {
		NONE, RIVALCHART, RIVALOPTION, REPLAYCHART, REPLAYOPTION;
		
		public static final ChartReplicationMode[] allMode = {NONE, RIVALCHART, RIVALOPTION};
		
		public static ChartReplicationMode get(String name) {
			for(ChartReplicationMode mode : allMode) {
				if(mode.name().equals(name)) {
					return mode;
				}
			}
			return NONE;
		}
		
	}
}
