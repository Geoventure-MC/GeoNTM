package fr.geoventure.geontm.capability;

import fr.geoventure.geontm.entity.EntityHbmProps;
import fr.geoventure.geontm.entity.EntityHbmProps.ContaminationEffect;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;

/** Raw per-entity dose values behind {@link GeoNtmLivingProps}; clamps and side effects stay in the facade. */
public interface LivingDoseStore {

    LivingDoseStore GEONTM = new LivingDoseStore() {
        @Override public double rads(LivingEntity e) { return GeoNtmLivingProps.getData(e).getRads(); }
        @Override public void setRads(LivingEntity e, double v) { GeoNtmLivingProps.getData(e).setRads(v); }
        @Override public double radEnv(LivingEntity e) { return GeoNtmLivingProps.getData(e).getRadsEnv(); }
        @Override public void setRadEnv(LivingEntity e, double v) { GeoNtmLivingProps.getData(e).setRadsEnv(v); }
        @Override public double radBuf(LivingEntity e) { return GeoNtmLivingProps.getData(e).getRadBuf(); }
        @Override public void setRadBuf(LivingEntity e, double v) { GeoNtmLivingProps.getData(e).setRadBuf(v); }
        @Override public double digamma(LivingEntity e) { return GeoNtmLivingProps.getData(e).getDigamma(); }
        @Override public void setDigamma(LivingEntity e, double v) { GeoNtmLivingProps.getData(e).setDigamma(v); }
        @Override public int asbestos(LivingEntity e) { return GeoNtmLivingProps.getData(e).getAsbestos(); }
        @Override public void setAsbestos(LivingEntity e, int v) { GeoNtmLivingProps.getData(e).setAsbestos(v); }
        @Override public int blackLung(LivingEntity e) { return GeoNtmLivingProps.getData(e).getBlacklung(); }
        @Override public void setBlackLung(LivingEntity e, int v) { GeoNtmLivingProps.getData(e).setBlacklung(v); }
        @Override public List<ContaminationEffect> contamination(LivingEntity e) {
            return GeoNtmLivingProps.getData(e).getContaminationEffectList();
        }
    };

    double rads(LivingEntity entity);

    void setRads(LivingEntity entity, double rads);

    double radEnv(LivingEntity entity);

    void setRadEnv(LivingEntity entity, double rads);

    double radBuf(LivingEntity entity);

    void setRadBuf(LivingEntity entity, double rads);

    double digamma(LivingEntity entity);

    void setDigamma(LivingEntity entity, double digamma);

    int asbestos(LivingEntity entity);

    void setAsbestos(LivingEntity entity, int asbestos);

    int blackLung(LivingEntity entity);

    void setBlackLung(LivingEntity entity, int blacklung);

    /** Live, mutable list; mutations must persist in the store. */
    List<ContaminationEffect> contamination(LivingEntity entity);
}
