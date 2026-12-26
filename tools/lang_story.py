"""Textos originais da campanha "Os Selos do Firmamento": personagens, falas, missões e mensagens."""
from lang import add

add('key.cosmoawakening.journal', 'Diário da campanha', 'Campaign journal')

for mid, pt, en in [('bento', 'Mestre Bento', 'Master Bento'), ('yrsa', 'Mestra Yrsa', 'Master Yrsa'),
                    ('anselmo', 'Mestre Anselmo', 'Master Anselmo'), ('celeste', 'Mestra Celeste', 'Master Celeste'),
                    ('ilan', 'Mestre Ilan', 'Master Ilan')]:
    add('master.cosmoawakening.' + mid, pt, en)
for wid, pt, en in [('renegado', 'Renegado', 'Renegade'), ('sentinela', 'Sentinela Boreal', 'Boreal Sentry'),
                    ('guardiao', 'Guardião das Marés', 'Tide Warden'), ('sombra', 'Sombra Errante', 'Wandering Shade'),
                    ('vigia', 'Vigia do Jardim', 'Garden Watcher')]:
    add('warrior.cosmoawakening.' + wid, pt, en)
for bid, pt, en in [('varek', 'Varek, o Renegado', 'Varek the Renegade'),
                    ('hrolf', 'Hrolf, Coração de Geada', 'Hrolf Frostheart'),
                    ('nerida', 'Nerida, a Maré Viva', 'Nerida, the Living Tide'),
                    ('remador', 'O Remador sem Nome', 'The Nameless Ferryman'),
                    ('aster', 'Aster, o Colecionador de Estrelas', 'Aster, Collector of Stars')]:
    add('boss.cosmoawakening.' + bid, pt, en)
for rid, pt, en in [('santuario', 'Santuário', 'Sanctuary'), ('asgard', 'Asgard', 'Asgard'),
                    ('submarino', 'Reino Submarino', 'Sunken Realm'), ('submundo', 'Mundo dos Mortos', 'World of the Dead'),
                    ('eliseos', 'Elíseos', 'Elysium')]:
    add('region.cosmoawakening.' + rid, pt, en)

add('entity.cosmoawakening.master', 'Mestre', 'Master')
add('entity.cosmoawakening.warrior', 'Guerreiro', 'Warrior')
add('entity.cosmoawakening.boss', 'Chefe', 'Boss')
add('block.cosmoawakening.challenge_seal', 'Selo do Desafio', 'Challenge Seal')
add('item.cosmoawakening.astrolabe', 'Astrolábio do Firmamento', 'Firmament Astrolabe')
add('tooltip.cosmoawakening.astrolabe', 'Clique direito para abrir o mapa das regiões', 'Right-click to open the region map')

# Capítulos e missões
for index, pt, en in [(0, 'Prólogo', 'Prologue'), (1, 'Capítulo 1: Santuário', 'Chapter 1: Sanctuary'),
                      (2, 'Capítulo 2: Asgard', 'Chapter 2: Asgard'),
                      (3, 'Capítulo 3: Reino Submarino', 'Chapter 3: Sunken Realm'),
                      (4, 'Capítulo 4: Mundo dos Mortos', 'Chapter 4: World of the Dead'),
                      (5, 'Capítulo 5: Elíseos', 'Chapter 5: Elysium')]:
    add('chapter.cosmoawakening.%d' % index, pt, en)

for qid, pt, en, dpt, den in [
    ('primeira_centelha', 'Primeira Centelha', 'First Spark',
     'Sinta o Cosmo: fique parado e conclua uma meditação (tecla M).',
     'Feel your Cosmo: stand still and finish one meditation (M key).'),
    ('escadaria', 'A Escadaria em Cinzas', 'The Ashen Stairway',
     'Use o Astrolábio para ir ao Santuário e enfrente os Renegados que rondam os arredores.',
     'Use the Astrolabe to reach the Sanctuary and face the Renegades prowling around it.'),
    ('renegado', 'O Renegado', 'The Renegade',
     'Varek tomou o primeiro selo. Toque o Selo do Desafio no centro da arena.',
     'Varek seized the first seal. Touch the Challenge Seal at the heart of the arena.'),
    ('inverno', 'Inverno sem Fim', 'Endless Winter',
     'Em Asgard, vença as Sentinelas Boreais e aprenda a segurar golpes (tecla H).',
     'In Asgard, beat the Boreal Sentries and learn to guard (H key).'),
    ('coracao_de_geada', 'Coração de Geada', 'Frostheart',
     'Desafie Hrolf na arena de Asgard e devolva o calor ao segundo selo.',
     'Challenge Hrolf in the Asgard arena and bring warmth back to the second seal.'),
    ('mare_sobe', 'A Maré Sobe', 'The Tide Rises',
     'No Reino Submarino, afaste os Guardiões das Marés usando suas técnicas (tecla R).',
     'In the Sunken Realm, drive back the Tide Wardens with your techniques (R key).'),
    ('mare_viva', 'A Maré Viva', 'The Living Tide',
     'Enfrente Nerida antes que o mar suspenso desabe.', 'Face Nerida before the hanging sea comes down.'),
    ('nomes_esquecidos', 'Nomes Esquecidos', 'Forgotten Names',
     'No Mundo dos Mortos, vença as Sombras Errantes e medite para não esquecer quem é.',
     'In the World of the Dead, defeat the Wandering Shades and meditate so you do not forget who you are.'),
    ('remador', 'O Remador', 'The Ferryman',
     'Chame o Remador sem Nome e liberte o quarto selo.', 'Call the Nameless Ferryman and free the fourth seal.'),
    ('jardim_imovel', 'O Jardim Imóvel', 'The Still Garden',
     'Nos Elíseos, derrote os Vigias do Jardim e esquive dos golpes deles (tecla G).',
     'In Elysium, defeat the Garden Watchers and dodge their blows (G key).'),
    ('colecionador', 'O Colecionador de Estrelas', 'The Collector of Stars',
     'Aster espera no centro do jardim. Devolva o firmamento ao céu.',
     'Aster waits at the heart of the garden. Give the firmament back to the sky.'),
]:
    add('quest.cosmoawakening.' + qid, pt, en)
    add('quest.cosmoawakening.%s.desc' % qid, dpt, den)

for otype, pt, en in [('meditate', 'Conclua meditações: %s', 'Finish meditations: %s'),
                      ('melee_hit', 'Acerte golpes carregados: %s', 'Land charged hits: %s'),
                      ('dodge', 'Esquive sob ataque: %s', 'Dodge under attack: %s'),
                      ('block', 'Bloqueie ataques: %s', 'Block attacks: %s'),
                      ('cast', 'Use técnicas: %s', 'Use techniques: %s'),
                      ('kill_warrior', 'Derrote: %s', 'Defeat: %s'),
                      ('kill_boss', 'Derrote %s', 'Defeat %s'),
                      ('travel', 'Viaje até: %s', 'Travel to: %s')]:
    add('objective.cosmoawakening.' + otype, pt, en)

# Falas dos mestres
for mid, hello, trial, lore in [
    ('bento',
     ('Mais um querendo carregar o céu nas costas? Primeiro aprenda a firmar os pés.',
      'Another one who wants to carry the sky? First learn to plant your feet.'),
     ('Força não é bater com raiva: é bater inteiro, no tempo certo.',
      'Strength is not hitting in anger: it is hitting with your whole self, at the right time.'),
     ('Este santuário guardava o primeiro dos cinco Selos do Firmamento. Varek era meu melhor aluno, até decidir que o selo pertencia a ele. Desde então o céu está rachado.',
      'This sanctuary kept the first of the five Seals of the Firmament. Varek was my best student, until he decided the seal belonged to him. The sky has been cracked ever since.')),
    ('yrsa',
     ('O frio daqui não perdoa quem cai no primeiro golpe. Veio aprender a ficar de pé?',
      'This cold does not forgive those who fall at the first blow. Did you come to learn to stay standing?'),
     ('Levante a guarda e deixe o golpe morrer em você.', 'Raise your guard and let the blow die against you.'),
     ('Hrolf guardava este selo comigo. Quando o inverno não passou, ele congelou o próprio coração para não desistir. Ainda ouço a voz dele dentro do gelo.',
      'Hrolf kept this seal with me. When winter would not end, he froze his own heart so he would not give up. I still hear his voice inside the ice.')),
    ('anselmo',
     ('Respire. Sim, dá para respirar aqui, se o Cosmo obedecer a você.',
      'Breathe. Yes, you can breathe here, if your Cosmo obeys you.'),
     ('Técnica sem controle é só barulho. Mostre precisão.', 'A technique without control is just noise. Show me precision.'),
     ('O mar suspenso sobre nós é o selo das marés. Nerida o sustentou sozinha por tanto tempo que já não sabe onde termina a água e onde começa ela.',
      'The sea hanging above us is the seal of tides. Nerida held it alone for so long that she no longer knows where the water ends and she begins.')),
    ('celeste',
     ('Aqui embaixo os nomes se apagam. Diga o seu enquanto ainda lembra.',
      'Down here names fade away. Say yours while you still remember it.'),
     ('Quem ouve o próprio Cosmo não se perde entre os mortos.', 'Whoever listens to their own Cosmo is not lost among the dead.'),
     ('O Remador leva as almas de uma margem à outra. Um dia esqueceu o próprio nome e passou a agarrar o selo para não precisar lembrar de mais nada.',
      'The Ferryman carries souls from one bank to the other. One day he forgot his own name, and now he clutches the seal so he never has to remember anything else.')),
    ('ilan',
     ('Bonito, não é? Não se distraia: aqui até as flores estão paradas demais.',
      'Pretty, isn\'t it? Stay sharp: even the flowers here are far too still.'),
     ('Velocidade é chegar onde o golpe não está.', 'Speed is being where the blow is not.'),
     ('Aster quis juntar todas as estrelas num só lugar para que nada mais mudasse. Por isso o jardim parou. Só quem se move pode acordá-lo.',
      'Aster wanted to gather every star in one place so nothing would ever change again. That is why the garden stopped. Only someone who keeps moving can wake it.')),
]:
    base = 'dialogue.cosmoawakening.%s.' % mid
    add(base + 'hello', *hello)
    add(base + 'trial', *trial)
    add(base + 'lore', *lore)

for mid, pt, en in [('bento', 'Prova: acerte %s golpes carregados.', 'Trial: land %s charged hits.'),
                    ('yrsa', 'Prova: bloqueie %s ataques de inimigos.', 'Trial: block %s enemy attacks.'),
                    ('anselmo', 'Prova: use técnicas %s vezes.', 'Trial: use techniques %s times.'),
                    ('celeste', 'Prova: conclua %s meditação.', 'Trial: finish %s meditation.'),
                    ('ilan', 'Prova: esquive sob ataque %s vezes.', 'Trial: dodge under attack %s times.')]:
    add('trial.cosmoawakening.' + mid, pt, en)

add('dialogue.cosmoawakening.start', 'Então comece.', 'Then begin.')
add('dialogue.cosmoawakening.progress', 'Sua prova está em andamento (%s/%s).', 'Your trial is under way (%s/%s).')
add('dialogue.cosmoawakening.busy', 'Você ainda deve uma prova a %s (%s/%s).', 'You still owe %s a trial (%s/%s).')
add('dialogue.cosmoawakening.rested', 'Por hoje basta. Volte amanhã.', 'Enough for today. Come back tomorrow.')
for option, pt, en in [('train', 'Quero treinar', 'I want to train'), ('accept', 'Aceito a prova', 'I accept the trial'),
                       ('abandon', 'Desistir da prova', 'Give up the trial'),
                       ('lore', 'O que aconteceu aqui?', 'What happened here?'), ('back', 'Voltar', 'Back'),
                       ('bye', 'Até logo', 'Farewell')]:
    add('dialogue.cosmoawakening.option.' + option, pt, en)

# Mensagens
for key, pt, en in [
    ('seal_outside', 'O selo só responde nas cinco regiões.', 'The seal only answers in the five regions.'),
    ('seal_peaceful', 'O selo dorme no modo pacífico.', 'The seal sleeps on peaceful difficulty.'),
    ('seal_locked', 'O selo ainda não reconhece você. Chegue à missão "%s".', 'The seal does not know you yet. Reach the quest "%s".'),
    ('seal_busy', 'O chefe já está na arena.', 'The boss is already in the arena.'),
    ('boss_arrives', '%s aceitou o desafio!', '%s answers the challenge!'),
    ('boss_phase', '%s entrou na fase %s!', '%s enters phase %s!'),
    ('boss_defeated', '%s foi derrotado! +%s fragmentos de Cosmo e +%s TP.', '%s is defeated! +%s Cosmo shards and +%s TP.'),
    ('need_astrolabe', 'Segure o Astrolábio para viajar.', 'Hold the Astrolabe to travel.'),
    ('region_locked', '%s ainda não foi liberada pela campanha.', '%s has not been unlocked by the campaign yet.'),
    ('no_dimension', 'A dimensão de %s não está carregada neste mundo.', 'The %s dimension is not loaded in this world.'),
    ('arrived', 'Você chegou: %s.', 'You have arrived: %s.'),
    ('quest_done', 'Missão concluída: %s', 'Quest complete: %s'),
    ('quest_new', 'Nova missão: %s', 'New quest: %s'),
    ('campaign_intro', 'Os cinco Selos do Firmamento foram quebrados. Abra o diário (J) para acompanhar a campanha.',
     'The five Seals of the Firmament are broken. Open your journal (J) to follow the campaign.'),
    ('campaign_done', 'Os Selos do Firmamento estão restaurados. A campanha foi concluída!',
     'The Seals of the Firmament are restored. The campaign is complete!'),
    ('reward_tp', '+%s Training Points', '+%s Training Points'),
    ('reward_armor', 'Armadura recebida: conjunto %s', 'Armor received: %s set'),
    ('reward_region', 'Região liberada: %s', 'Region unlocked: %s'),
    ('reward_astrolabe', 'Você recebeu o Astrolábio do Firmamento. Clique direito para viajar.',
     'You received the Firmament Astrolabe. Right-click it to travel.'),
    ('trial_progress', 'Prova de %s: %s/%s', '%s\'s trial: %s/%s'),
    ('trial_done', 'Prova concluída com %s! %s +1 e +1 TP.', 'Trial complete with %s! %s +1 and +1 TP.'),
]:
    add('msg.cosmoawakening.' + key, pt, en)

for key, pt, en in [('travel', 'Mapa do Astrolábio', 'Astrolabe map'), ('travel_here', '%s (você está aqui)', '%s (you are here)'),
                    ('travel_locked', '%s (bloqueada)', '%s (locked)'), ('travel_back', 'Voltar ao mundo comum', 'Return to the world'),
                    ('journal', 'Diário', 'Journal'), ('close', 'Fechar', 'Close'),
                    ('journal_regions', 'Regiões liberadas:', 'Unlocked regions:'),
                    ('journal_trial', 'Prova de %s: %s/%s', '%s\'s trial: %s/%s'),
                    ('journal_rewards', 'Recompensas:', 'Rewards:'), ('reward_tp', '%s TP', '%s TP')]:
    add('screen.cosmoawakening.' + key, pt, en)
