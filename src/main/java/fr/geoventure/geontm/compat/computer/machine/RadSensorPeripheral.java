package fr.geoventure.geontm.compat.computer.machine;

import fr.geoventure.geontm.compat.computer.SnapshotPeripheral;
import fr.geoventure.geontm.tileentity.machine.TileEntityRadSensor;
import fr.geoventure.geocore.computer.ComputerMethod;

/** 1.12.2 {@code TileEntityRadSensor}'s component {@code radsensor}. */
public final class RadSensorPeripheral extends SnapshotPeripheral<TileEntityRadSensor> {

    private static final int RADS = 0;
    private static final int DOSE = 1;

    public RadSensorPeripheral(TileEntityRadSensor machine) {
        super(machine, "radsensor", 2, 0);
    }

    @Override
    protected void capture(TileEntityRadSensor machine) {
        put(RADS, machine.chunkRads);
        put(DOSE, machine.recievedDose);
    }

    @ComputerMethod
    public final Object[] getRads() {
        return read(s -> new Object[]{s.doubleAt(RADS)});
    }

    @ComputerMethod
    public final Object[] getDose() {
        return read(s -> new Object[]{s.doubleAt(DOSE)});
    }

    @ComputerMethod(mainThread = true)
    public final Object[] resetDose() {
        machine().recievedDose = 0;
        machine().setChanged();
        return new Object[]{null};
    }
}
