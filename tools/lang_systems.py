"""Textos da frente de sistemas: nível do Cavaleiro, sentidos e meditação.

Ficam num arquivo próprio para não disputar linhas com os textos de telas da frente visual.
"""
from lang import add

add('key.cosmoawakening.burn', 'Queimar o Cosmo', 'Burn your Cosmo')

# Despertar e sentidos
add('msg.cosmoawakening.awakening', 'Seu Cosmo evoluiu! Despertar %s.', 'Your Cosmo has evolved! Awakening %s.')
add('msg.cosmoawakening.sense6', 'Sexto Sentido desperto (intuição): a esquiva recarrega mais rápido e protege por mais tempo.',
    'Sixth Sense awakened (intuition): your dodge recharges faster and protects for longer.')
add('msg.cosmoawakening.sense7', 'Sétimo Sentido desperto: aperte B ou use /cosmo burn para queimar o Cosmo.',
    'Seventh Sense awakened: press B or use /cosmo burn to burn your Cosmo.')
add('msg.cosmoawakening.sense8', 'Arayashiki desperto: uma vez por dia você recusa um golpe fatal, e seu Cosmo se recupera mais rápido no Mundo dos Mortos.',
    'Arayashiki awakened: once a day you refuse a fatal blow, and your Cosmo recovers faster in the World of the Dead.')

add('msg.cosmoawakening.burn_start', 'Cosmo em chamas! +%s%% de dano por %s s.', 'Your Cosmo is ablaze! +%s%% damage for %s s.')
add('msg.cosmoawakening.burn_locked', 'Queimar o Cosmo exige o Sétimo Sentido (despertar %s).',
    'Burning your Cosmo requires the Seventh Sense (awakening %s).')
add('msg.cosmoawakening.burn_active', 'Seu Cosmo já está em chamas.', 'Your Cosmo is already ablaze.')
add('msg.cosmoawakening.burn_cooldown', 'Seu Cosmo ainda se recompõe: %s s.', 'Your Cosmo is still recovering: %s s.')
add('msg.cosmoawakening.burn_cost', 'Você precisa de %s de Cosmo para queimá-lo.', 'You need %s Cosmo to burn it.')
add('msg.cosmoawakening.rebirth', 'Arayashiki! Você se recusa a atravessar o limiar.', 'Arayashiki! You refuse to cross the threshold.')

# Nível do Cavaleiro
add('msg.cosmoawakening.level_up', 'Nível do Cavaleiro: %s!', 'Saint level: %s!')
add('msg.cosmoawakening.level_up_tp', 'Nível do Cavaleiro: %s! +%s TP.', 'Saint level: %s! +%s TP.')
add('msg.cosmoawakening.xp_gained', '+%s XP', '+%s XP')
add('msg.cosmoawakening.xp_retro', 'Sua jornada até aqui foi reconhecida: +%s XP.', 'Your journey so far has been recognized: +%s XP.')
add('msg.cosmoawakening.status_level', 'Nível do Cavaleiro: %s (%s/%s XP)', 'Saint level: %s (%s/%s XP)')
add('msg.cosmoawakening.status_level_max', 'Nível do Cavaleiro: %s (máximo)', 'Saint level: %s (maximum)')
add('msg.cosmoawakening.status_rebirth_ready', 'Arayashiki: pronto.', 'Arayashiki: ready.')
add('msg.cosmoawakening.status_rebirth_used', 'Arayashiki: já usado hoje.', 'Arayashiki: already used today.')

# Meditação
add('msg.cosmoawakening.meditation_done', 'Meditação concluída: +1 TP e +10 de Cosmo (%s de %s hoje).',
    'Meditation complete: +1 TP and +10 Cosmo (%s of %s today).')
add('msg.cosmoawakening.meditation_rest', 'Meditação concluída: +10 de Cosmo. Por hoje a mente já aprendeu o que podia.',
    'Meditation complete: +10 Cosmo. Your mind has learned all it can for today.')
