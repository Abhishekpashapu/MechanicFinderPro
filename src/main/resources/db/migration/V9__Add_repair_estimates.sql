-- =============================================================================
-- V9: Add repair_estimates table for AI recommendation engine
-- =============================================================================

CREATE TABLE repair_estimates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_type VARCHAR(10) NOT NULL COMMENT 'BIKE or CAR',
    problem_category VARCHAR(100) NOT NULL,
    problem_description VARCHAR(500) NOT NULL,
    suggested_fix TEXT NOT NULL,
    keywords VARCHAR(500) DEFAULT NULL,
    estimated_cost_min DECIMAL(10,2) DEFAULT NULL,
    estimated_cost_max DECIMAL(10,2) DEFAULT NULL,
    estimated_time_min INT NOT NULL COMMENT 'minutes',
    estimated_time_max INT NOT NULL COMMENT 'minutes',
    difficulty_level VARCHAR(20) DEFAULT NULL COMMENT 'EASY, MEDIUM, HARD',
    common_rating DOUBLE NOT NULL DEFAULT 0.5 COMMENT '0.0-1.0',
    required_parts TEXT DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_repair_vehicle_type (vehicle_type),
    INDEX idx_repair_category (problem_category),
    INDEX idx_repair_keywords (keywords)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- BIKE REPAIR ESTIMATES (40+ problems)
-- =============================================================================
INSERT INTO repair_estimates (vehicle_type, problem_category, problem_description, suggested_fix, keywords, estimated_cost_min, estimated_cost_max, estimated_time_min, estimated_time_max, difficulty_level, common_rating, required_parts) VALUES

-- Engine Problems
('BIKE', 'Engine', 'Engine not starting / No crank', 'Check spark plug condition, inspect fuel supply, test battery voltage, clean carburetor if needed. Replace spark plug if fouled.', 'engine,start,crank,no start,battery,spark plug,fuel', 500.00, 2000.00, 60, 180, 'MEDIUM', 0.95, 'Spark plug, Air filter, Battery'),
('BIKE', 'Engine', 'Engine misfiring / Loss of power', 'Inspect and clean spark plug, check fuel filter, clean carburetor jets, verify ignition timing. Replace air filter if clogged.', 'misfire,power loss,hesitation,engine stumble', 300.00, 1500.00, 45, 150, 'MEDIUM', 0.85, 'Spark plug, Air filter, Fuel filter'),
('BIKE', 'Engine', 'Engine overheating', 'Check coolant level (if liquid-cooled), inspect radiator for blockages, verify oil level, clean engine fins (air-cooled). Replace thermostat if stuck.', 'overheating,hot,high temperature,coolant', 400.00, 2500.00, 60, 200, 'MEDIUM', 0.70, 'Coolant, Thermostat, Radiator cap'),
('BIKE', 'Engine', 'Excessive smoke from exhaust', 'White smoke indicates coolant leak; blue smoke indicates oil burning (worn piston rings/valve seals); black smoke indicates rich fuel mixture. Inspect accordingly.', 'smoke,exhaust smoke,white smoke,blue smoke,burning oil', 800.00, 5000.00, 120, 360, 'HARD', 0.75, 'Piston rings, Valve seals, Head gasket'),
('BIKE', 'Engine', 'Engine makes knocking noise', 'Check oil level and quality, inspect valve clearance, listen for bearing knock. Top-end noise = valve adjustment; bottom-end noise = crank/rod bearing.', 'knocking,noise,engine noise,ticking,valve', 500.00, 4000.00, 90, 300, 'HARD', 0.65, 'Engine oil, Valve shims, Bearings'),

-- Electrical Problems
('BIKE', 'Electrical', 'Battery not charging', 'Test stator output with multimeter, check regulator/rectifier, inspect wiring harness for damage. Replace regulator if output is unstable.', 'battery,charging,no charge,stator,regulator', 400.00, 2500.00, 60, 180, 'MEDIUM', 0.80, 'Regulator/Rectifier, Fuse, Battery'),
('BIKE', 'Electrical', 'Headlight / Taillight not working', 'Check bulb condition, test fuse, inspect wiring for breaks, check switch contacts. Replace bulb if filament is broken.', 'headlight,light,taillight,no light,bulb,fuse', 100.00, 800.00, 30, 90, 'EASY', 0.85, 'Bulb, Fuse, Relay'),
('BIKE', 'Electrical', 'Turn signals not blinking', 'Check flasher relay, inspect bulb condition, test switch contacts, look for loose wiring. Replace flasher unit if faulty.', 'indicator,turn signal,blinker,flasher,relay', 100.00, 500.00, 30, 60, 'EASY', 0.75, 'Flasher relay, Bulb'),
('BIKE', 'Electrical', 'Horn not working', 'Test horn by direct battery connection, check fuse, inspect switch contacts, clean horn adjustment screw.', 'horn,no horn,beep,sound', 50.00, 400.00, 15, 45, 'EASY', 0.70, 'Horn, Fuse'),
('BIKE', 'Electrical', 'Starter motor not engaging', 'Check starter relay click, test battery voltage, inspect starter motor brushes, check starter clutch. Tap starter motor gently with a tool to free stuck brushes.', 'starter,start motor,click,no crank,starter relay', 300.00, 3000.00, 60, 240, 'MEDIUM', 0.78, 'Starter relay, Starter motor, Battery'),

-- Brake Problems
('BIKE', 'Brakes', 'Brake not gripping / Spongy brake lever', 'Check brake pad thickness, inspect disc for warping, bleed brake fluid (hydraulic), adjust brake cable (mechanical). Replace pads if below 2mm.', 'brake,spongy,no brake,grip,pads,fluid', 200.00, 1500.00, 30, 120, 'MEDIUM', 0.90, 'Brake pads, Brake fluid, Brake cable'),
('BIKE', 'Brakes', 'Brake lever / pedal too hard', 'Check for seized caliper piston, lubricate brake pivot points, inspect brake line for kinking. Rebuild caliper if piston is stuck.', 'hard brake,stiff,caliper,seized,piston', 300.00, 2000.00, 60, 180, 'MEDIUM', 0.60, 'Brake caliper kit, Brake fluid'),
('BIKE', 'Brakes', 'Squeaking / Squealing noise when braking', 'Remove brake pads and sand lightly, clean disc with brake cleaner, apply copper grease to pad backs. Replace glazed pads if needed.', 'squeak,squeal,noise,brake noise,sound', 100.00, 600.00, 20, 60, 'EASY', 0.88, 'Brake pads, Copper grease'),

-- Tire / Wheel Problems
('BIKE', 'Tires & Wheels', 'Puncture / Flat tire', 'Locate puncture with soap water, remove wheel, dismount tire, patch from inside or use plug kit. Replace tire if sidewall damage.', 'puncture,flat tire,tire,tyre,patch,hole', 100.00, 600.00, 30, 90, 'MEDIUM', 0.95, 'Puncture kit, Inner tube'),
('BIKE', 'Tires & Wheels', 'Tire worn out / Low tread', 'Check tread depth indicator. Replace tire if tread depth below 1.6mm (legal limit). Always replace in pairs for best handling.', 'worn tire,tread,wheel replacement,bald tire', 800.00, 3000.00, 30, 90, 'MEDIUM', 0.80, 'New tire, Wheel weights'),
('BIKE', 'Tires & Wheels', 'Wheel wobble / Unstable at speed', 'Check wheel bearing play, inspect spoke tension (spoked wheels), verify rim trueness, check steering head bearing. True rim or replace bearings.', 'wobble,unstable,shaking,vibration,wheel bearing', 300.00, 2000.00, 60, 180, 'MEDIUM', 0.72, 'Wheel bearings, Spokes'),

-- Suspension Problems
('BIKE', 'Suspension', 'Front fork leaking oil', 'Inspect fork seal for damage, clean seal lips with seal mate, replace fork seals if leaking persists. Check fork oil level and condition.', 'fork leak,fork oil,suspension,front fork,seal', 400.00, 2500.00, 90, 240, 'MEDIUM', 0.68, 'Fork seals, Fork oil'),
('BIKE', 'Suspension', 'Rear shock absorber weak', 'Check preload adjustment, inspect for oil leaks, test rebound damping. Replace shock if no adjustment helps.', 'rear shock,suspension,bumpy,hard ride,absorber', 1500.00, 8000.00, 60, 180, 'HARD', 0.55, 'Rear shock absorber'),

-- Transmission Problems
('BIKE', 'Transmission', 'Clutch slipping', 'Check clutch cable free play, inspect clutch plates for wear, check clutch springs. Replace clutch plates if glazed or worn.', 'clutch,slip,slipping,gear,clutch plates', 500.00, 3000.00, 60, 180, 'MEDIUM', 0.72, 'Clutch plates, Clutch springs, Clutch cable'),
('BIKE', 'Transmission', 'Hard to shift gears', 'Adjust clutch cable, check engine oil level, inspect shift linkage, look for bent shift fork. Change oil if old/contaminated.', 'gear shift,hard shift,transmission,gearbox,stiff', 200.00, 1500.00, 30, 120, 'MEDIUM', 0.70, 'Engine oil, Shift lever'),
('BIKE', 'Transmission', 'Chain loose / worn', 'Check chain slack (should be 25-35mm), lubricate chain, adjust tension. Replace chain and sprockets if stretched beyond limit.', 'chain,loose chain,sprocket,chain adjust,slack', 200.00, 2000.00, 30, 90, 'EASY', 0.88, 'Chain, Sprockets, Chain lube'),

-- Cooling / Fuel
('BIKE', 'Cooling & Fuel', 'Fuel leak from carburetor', 'Check float valve needle, inspect carburetor bowl gasket, tighten drain screw. Clean carburetor if gummed up.', 'fuel leak,petrol leak,carburetor,overflow,gas', 200.00, 1000.00, 45, 120, 'MEDIUM', 0.65, 'Carburetor gasket kit, Float valve'),
('BIKE', 'Cooling & Fuel', 'Poor fuel economy', 'Clean air filter, check tire pressure, inspect spark plug condition, adjust carburetor mixture. Ride at steady speeds.', 'fuel economy,mileage,petrol,gasoline,efficiency', 200.00, 1200.00, 30, 120, 'EASY', 0.82, 'Air filter, Spark plug'),

-- Body / Other
('BIKE', 'Body & Accessories', 'Speedometer not working', 'Check speedo cable for breakage, inspect drive gear at wheel, test speedometer unit. Replace cable if inner wire is broken.', 'speedometer,speedo,dashboard,odo,meter', 200.00, 1500.00, 30, 90, 'EASY', 0.60, 'Speedometer cable, Speedometer drive'),
('BIKE', 'Body & Accessories', 'Side stand / Center stand spring broken', 'Replace spring with OEM part. Check stand pivot for rust and lubricate.', 'stand,side stand,center stand,spring,park', 50.00, 300.00, 15, 30, 'EASY', 0.50, 'Stand spring'),
('BIKE', 'Body & Accessories', 'Seat torn / Damaged', 'Replace seat cover or entire seat foam. Recover with new upholstery for best results.', 'seat,torn seat,seat cover,upholstery,cushion', 300.00, 2000.00, 30, 120, 'EASY', 0.45, 'Seat cover, Foam');

-- =============================================================================
-- CAR REPAIR ESTIMATES (50+ problems)
-- =============================================================================
INSERT INTO repair_estimates (vehicle_type, problem_category, problem_description, suggested_fix, keywords, estimated_cost_min, estimated_cost_max, estimated_time_min, estimated_time_max, difficulty_level, common_rating, required_parts) VALUES

-- Engine Problems
('CAR', 'Engine', 'Check Engine Light (CEL) on', 'Read OBD-II diagnostic codes with scanner. Common causes: oxygen sensor, loose gas cap, catalytic converter, spark plugs, MAF sensor. Repair based on specific code.', 'check engine light,cel,dashboard light,engine warning,mil', 500.00, 5000.00, 30, 180, 'MEDIUM', 0.95, 'Varies by code'),
('CAR', 'Engine', 'Engine overheating', 'Check coolant level, inspect radiator for leaks, test thermostat operation, verify cooling fan function. Flush cooling system if contaminated.', 'overheating,hot,temperature,coolant,radiator,fan', 1000.00, 8000.00, 60, 240, 'MEDIUM', 0.80, 'Coolant, Thermostat, Radiator cap, Water pump'),
('CAR', 'Engine', 'Engine vibration at idle', 'Check engine mounts for cracks, inspect spark plugs, clean throttle body, test fuel injectors. Replace worn engine mounts.', 'vibration,idle,shake,rough idle,engine mount', 500.00, 5000.00, 60, 240, 'MEDIUM', 0.70, 'Engine mounts, Spark plugs'),
('CAR', 'Engine', 'Engine stalling', 'Clean throttle body, check IAC valve, test fuel pump pressure, inspect vacuum hoses. Replace fuel filter if clogged.', 'stalling,die,shut off,idle,stall', 400.00, 3000.00, 60, 180, 'MEDIUM', 0.75, 'Fuel filter, IAC valve, Throttle body cleaner'),
('CAR', 'Engine', 'Timing belt replacement needed', 'Remove accessory belts, set engine to TDC, replace timing belt and tensioner. Recommended every 60,000-100,000 km.', 'timing belt,timing chain,belt service,service,scheduled', 3000.00, 12000.00, 180, 360, 'HARD', 0.60, 'Timing belt kit, Tensioner, Water pump'),

-- AC Problems
('CAR', 'AC & Climate', 'AC not cooling / Blowing warm air', 'Check refrigerant pressure, inspect compressor clutch operation, test condenser fan. Recharge AC system with correct refrigerant.', 'ac,aircon,no cool,warm air,refrigerant,compressor', 800.00, 8000.00, 60, 240, 'MEDIUM', 0.88, 'Refrigerant, AC compressor, Condenser'),
('CAR', 'AC & Climate', 'AC compressor noisy', 'Check compressor clutch bearing, inspect belt tension, listen for internal compressor noise. Replace compressor if internal damage.', 'ac noise,compressor noise,squeal,ac sound', 2000.00, 12000.00, 120, 300, 'HARD', 0.55, 'AC compressor, Compressor clutch'),
('CAR', 'AC & Climate', 'AC blowing bad smell', 'Replace cabin air filter, clean evaporator with antimicrobial spray, check for water drain blockage causing mold.', 'ac smell,bad odor,musty,fungus,cabin filter', 300.00, 2000.00, 30, 90, 'EASY', 0.72, 'Cabin air filter, AC cleaner'),

-- Electrical Problems
('CAR', 'Electrical', 'Car battery dead / Jump start needed', 'Test battery voltage, check charging system output, inspect terminals for corrosion. Replace battery if more than 3 years old.', 'battery,dead battery,jump start,crank,no start', 2000.00, 6000.00, 15, 60, 'EASY', 0.92, 'Battery'),
('CAR', 'Electrical', 'Alternator not charging', 'Test alternator output (13.5-14.5V), check belt tension, inspect wiring connections. Replace alternator if output is low.', 'alternator,charging,no charge,electrical,battery light', 3000.00, 12000.00, 60, 180, 'MEDIUM', 0.65, 'Alternator, Drive belt'),
('CAR', 'Electrical', 'Starter motor failure', 'Check starter relay click, test battery voltage at starter, inspect starter solenoid. Replace starter assembly if solenoid is bad.', 'starter,no start,click,starting,crank', 2000.00, 8000.00, 60, 180, 'MEDIUM', 0.70, 'Starter motor, Starter relay'),

-- Brake Problems
('CAR', 'Brakes', 'Brake pads worn / Squealing noise', 'Inspect pad thickness (min 3mm), check rotor surface, replace pads if below minimum. Resurface or replace rotors if scored.', 'brake pads,brake noise,squeal,brake service,brake', 1500.00, 6000.00, 60, 150, 'MEDIUM', 0.90, 'Brake pads, Brake rotors'),
('CAR', 'Brakes', 'Brake pedal going to floor', 'Check brake fluid level, inspect for leaks at calipers/wheel cylinders, master cylinder failure. Bleed air from brake system.', 'brake pedal,soft brake,floor,fluid,brake leak', 1000.00, 8000.00, 60, 240, 'HARD', 0.78, 'Brake fluid, Master cylinder, Brake lines'),
('CAR', 'Brakes', 'ABS light on dashboard', 'Scan ABS module for fault codes, check wheel speed sensors for debris/damage, test ABS pump. Replace faulty speed sensor.', 'abs,abs light,traction control,brake light,anti-lock', 500.00, 5000.00, 60, 180, 'MEDIUM', 0.65, 'Wheel speed sensor, ABS module'),
('CAR', 'Brakes', 'Car pulls to one side when braking', 'Check brake caliper for sticking, inspect brake hose for collapse, verify tire pressure, check alignment. Rebuild or replace caliper.', 'pulls,pulling,brake pull,one side,caliper', 800.00, 4000.00, 60, 180, 'MEDIUM', 0.72, 'Brake caliper, Brake hose'),

-- Suspension & Steering
('CAR', 'Suspension', 'Car bouncing / Rough ride', 'Test shock absorbers by pushing down each corner, inspect for oil leaks, check bump stops. Replace shock absorbers in pairs.', 'bouncing,rough ride,suspension,shock absorber,bumpy', 3000.00, 15000.00, 120, 240, 'MEDIUM', 0.75, 'Shock absorbers, Strut mounts'),
('CAR', 'Suspension', 'Knocking noise from front suspension', 'Check stabilizer bar links, inspect control arm bushings, test ball joints, check tie rod ends. Replace worn components.', 'knocking,suspension noise,front noise,bushings,ball joint', 1000.00, 6000.00, 90, 240, 'MEDIUM', 0.80, 'Stabilizer links, Control arm bushings, Ball joints'),
('CAR', 'Suspension', 'Steering wheel vibration', 'Balance tires, check wheel alignment, inspect steering rack for play, check CV joints. Road force balance tires if needed.', 'steering vibration,shake,wobble,wheel balance,alignment', 400.00, 3000.00, 30, 120, 'EASY', 0.82, 'Wheel weights, Alignment service'),

-- Transmission
('CAR', 'Transmission', 'Automatic transmission slipping', 'Check transmission fluid level and condition, inspect for leaks, test shift solenoids. Flush transmission and replace filter.', 'transmission slip,automatic,gearbox,slipping,atf', 2000.00, 15000.00, 60, 240, 'HARD', 0.60, 'ATF fluid, Transmission filter, Shift solenoid'),
('CAR', 'Transmission', 'Manual transmission hard to shift', 'Check clutch master/slave cylinder, inspect clutch disc wear, adjust shift linkage, change transmission oil.', 'manual shift,hard shift,clutch,gearbox,manual', 1000.00, 8000.00, 120, 360, 'HARD', 0.55, 'Clutch kit, Transmission oil, Shift cables'),
('CAR', 'Transmission', 'Clutch slipping (manual)', 'Adjust clutch pedal free play, inspect clutch disc for oil contamination, check pressure plate. Replace clutch assembly if worn.', 'clutch slip,slipping,burning smell,clutch pedal,manual', 3000.00, 15000.00, 180, 360, 'HARD', 0.68, 'Clutch kit, Pressure plate, Release bearing'),

-- Exhaust
('CAR', 'Exhaust', 'Exhaust loud / Holes in exhaust', 'Inspect exhaust system for rust holes, check gaskets at manifold and joints, look for broken hangers. Patch small holes or replace section.', 'exhaust,loud,noise,hole,rust,broken', 500.00, 5000.00, 60, 180, 'MEDIUM', 0.65, 'Exhaust gasket, Exhaust pipe section, Muffler'),
('CAR', 'Exhaust', 'Catalytic converter failure', 'Check for P0420/P0430 codes, inspect converter for physical damage, test oxygen sensor readings. Replace catalytic converter and O2 sensors.', 'catalytic converter,cat,emissions,p0420,check engine', 5000.00, 30000.00, 120, 240, 'HARD', 0.50, 'Catalytic converter, Oxygen sensors'),

-- Cooling System
('CAR', 'Cooling System', 'Coolant leak', 'Pressure test cooling system, inspect radiator, hoses, water pump, and heater core for leaks. Replace leaking component.', 'coolant leak,water leak,antifreeze,leaking,overflow', 500.00, 5000.00, 60, 180, 'MEDIUM', 0.78, 'Radiator hose, Coolant, Clamps'),
('CAR', 'Cooling System', 'Radiator fan not working', 'Check fan fuse and relay, test fan motor with direct battery power, inspect temperature sensor. Replace faulty fan motor or relay.', 'radiator fan,cooling fan,no fan,overheating,electric fan', 500.00, 4000.00, 30, 120, 'EASY', 0.62, 'Cooling fan motor, Fan relay, Temp sensor'),
('CAR', 'Cooling System', 'Water pump failure', 'Look for coolant weep hole leak, listen for bearing noise, check for loose pulley. Replace water pump and timing belt together.', 'water pump,coolant pump,weep hole,leak,noise', 2000.00, 10000.00, 120, 300, 'HARD', 0.58, 'Water pump, Gasket, Coolant'),

-- Tires & Wheels
('CAR', 'Tires & Wheels', 'Flat tire / Puncture', 'Locate puncture, remove tire, repair with patch from inside or plug. Replace tire if damage is in sidewall or tread is below 1.6mm.', 'flat tire,puncture,tyre,hole,blowout', 200.00, 1500.00, 30, 90, 'EASY', 0.92, 'Tire patch kit, Valve stem'),
('CAR', 'Tires & Wheels', 'Tire pressure monitoring system (TPMS) light', 'Check and inflate tires to recommended pressure, test TPMS sensors with tool, replace sensor battery or sensor if needed.', 'tpms,tire pressure,tire sensor,low pressure,light', 500.00, 4000.00, 30, 90, 'EASY', 0.55, 'TPMS sensor, Valve core'),
('CAR', 'Tires & Wheels', 'Wheel alignment needed', 'Mount vehicle on alignment rack, adjust camber, caster, and toe to manufacturer specs. Recommended every 2 years or after suspension work.', 'alignment,wheel alignment,camber,toe,steering', 500.00, 2000.00, 30, 60, 'EASY', 0.70, 'Alignment service'),

-- Fuel System
('CAR', 'Fuel System', 'Engine runs rough / Hesitates on acceleration', 'Clean fuel injectors, check fuel pressure, inspect MAF sensor, replace fuel filter. Use fuel system cleaner additive.', 'rough,hesitate,acceleration,sputter,fuel injector', 500.00, 4000.00, 60, 180, 'MEDIUM', 0.72, 'Fuel filter, Fuel injector cleaner, MAF sensor'),
('CAR', 'Fuel System', 'Fuel pump failure', 'Check fuel pump fuse/relay, listen for pump prime (2 sec when key on), test fuel pressure. Replace fuel pump assembly if dead.', 'fuel pump,no fuel,prime,pressure,gas pump', 3000.00, 12000.00, 120, 240, 'HARD', 0.58, 'Fuel pump assembly, Fuel filter'),

-- Heating & Cooling
('CAR', 'Heater & Defroster', 'Heater not blowing hot air', 'Check coolant level, test heater control valve, inspect blend door actuator, flush heater core if clogged.', 'heater,no heat,warm,cold,defroster,blend door', 500.00, 5000.00, 60, 240, 'MEDIUM', 0.60, 'Heater core, Coolant, Heater control valve'),
('CAR', 'Heater & Defroster', 'Windshield defroster not working', 'Check blower motor function, test defroster vent actuator, inspect HVAC controls. Clear debris from defroster vents.', 'defroster,windshield,fog,defog,blower', 300.00, 3000.00, 30, 120, 'EASY', 0.45, 'Blower motor resistor, Cabin filter'),

-- Body & Interior
('CAR', 'Body & Interior', 'Power window not working', 'Check window switch with multimeter, test window motor direct power, inspect regulator cable condition. Replace regulator if cable is broken.', 'window,power window,no window,stuck,regulator', 1000.00, 5000.00, 60, 180, 'MEDIUM', 0.65, 'Window regulator, Window motor, Switch'),
('CAR', 'Body & Interior', 'Door lock not working', 'Check central locking fuse, test actuator motor, inspect linkage. Replace door lock actuator if no response.', 'door lock,central locking,lock,unlock,actuator', 500.00, 4000.00, 60, 150, 'MEDIUM', 0.55, 'Door lock actuator'),
('CAR', 'Body & Interior', 'Rearview mirror broken', 'Replace mirror glass or entire assembly. For auto-dimming mirrors, check wiring and replace complete unit.', 'mirror,rearview,side mirror,broken,glass', 500.00, 5000.00, 30, 90, 'EASY', 0.30, 'Mirror assembly, Mirror glass'),
('CAR', 'Body & Interior', 'Windshield crack / Chip', 'Assess crack size. Small chips (<1 inch) can be resin-filled. Larger cracks require full windshield replacement.', 'windshield,crack,chip,glass,windscreen', 1500.00, 15000.00, 60, 240, 'MEDIUM', 0.75, 'Windshield, Adhesive kit'),

-- Belts & Fluids
('CAR', 'Belts & Fluids', 'Serpentine belt squeaking', 'Check belt tension, inspect for glazing/cracks, apply belt dressing for temporary fix. Replace belt if more than 4 years old.', 'belt,squeak,serpentine,noise,accessory', 500.00, 3000.00, 30, 90, 'EASY', 0.78, 'Serpentine belt, Belt tensioner'),
('CAR', 'Belts & Fluids', 'Engine oil change due', 'Drain old oil, replace oil filter, refill with manufacturer-recommended grade. Reset oil life indicator if equipped.', 'oil change,engine oil,service,lube,maintenance', 1500.00, 4000.00, 30, 60, 'EASY', 0.94, 'Engine oil, Oil filter, Drain plug washer'),
('CAR', 'Belts & Fluids', 'Transmission fluid flush', 'Drain transmission fluid, replace filter (if equipped), refill with correct spec fluid. Use fluid exchange machine for complete flush.', 'transmission fluid,atf,flush,service,gearbox', 1500.00, 6000.00, 30, 90, 'MEDIUM', 0.45, 'Transmission fluid, Filter gasket'),
('CAR', 'Belts & Fluids', 'Brake fluid flush', 'Bleed all four brakes in proper sequence, refill with DOT 3/4 fluid. Recommended every 2 years or 40,000 km.', 'brake fluid,flush,bleed,brake service,dot', 500.00, 2000.00, 30, 90, 'MEDIUM', 0.50, 'Brake fluid DOT4'),
('CAR', 'Belts & Fluids', 'Coolant flush / Change', 'Drain old coolant, flush system with water, refill with correct coolant mixture (typically 50:50).', 'coolant flush,antifreeze,radiator flush,cooling service', 800.00, 3000.00, 30, 90, 'EASY', 0.55, 'Coolant, Distilled water');
