#ifndef PACKETS_H_
#define PACKETS_H_

// Doors bit field
#define DOOR_FRONT_LEFT 					0x0001
#define DOOR_FRONT_RIGHT 					0x0002
#define DOOR_MIDDLE_LEFT  					0x0004
#define DOOR_MIDDLE_RIGHT 					0x0008
#define DOOR_AFT_LEFT 						0x0010
#define DOOR_AFT_RIGHT 						0x0020
#define DOOR_FRONT_CARGO 					0x0040
#define DOOR_AFT_CARGO 						0x0080
#define DOOR_BULK 							0x0100
#define DOOR_EMERGENCY_FWD_LEFT_OVERWING 	0x0200
#define DOOR_EMERGENCY_AFT_LEFT_OVERWING 	0x0400
#define DOOR_EMERGENCY_FWD_RIGHT_OVERWING 	0x0800
#define DOOR_EMERGENCY_AFT_RIGHT_OVERWING 	0x1000
#define DOOR_AVIONIC_EQUIP				 	0x2000
#define DOOR_AVIONIC_AFT				 	0x4000
#define DOOR_AIR_STAIRS			 			0x8000

// Barometers modes bit field
#define BARO_CAPT_UNIT      0x0001
#define BARO_CAPT_STD       0x0002
#define BARO_CAPT_HIDE      0x0004
#define BARO_CAPT_BOX       0x0008
#define BARO_CAPT_STD_BOX   0x0010
#define BARO_FO_UNIT        0x0020
#define BARO_FO_STD         0x0040
#define BARO_FO_HIDE        0x0080
#define BARO_FO_BOX         0x0100
#define BARO_FO_STD_BOX     0x0200
#define BARO_STANDBY_UNIT   0x0400
#define BARO_STANDBY_STD    0x0800
#define BARO_STANDBY_HIDE   0x1000


// packet creation functions
int createADCPacket(void);
int createAuxiliarySystemsPacket(void);
int createAvionicsPacket(void);
int createCustomAvionicsPacket(void);
int createNDRangePacket(void);
int createEnginesPacket(void);
int createStaticPacket(void);
int createFmsPackets(void);
int createTcasPacket(void);
int createRemoteCommandPacket(int command);

// command packet decode function
void decodeIncomingPacket(void);

// The data packets
extern struct SimDataPacket       sim_packet;
extern struct FmsDataPacket       fms_packet[10];
extern struct TcasDataPacket      tcas_packet;
extern struct IncomingPacket      efis_packet;
extern struct RemoteCommandPacket rcmd_packet;

#endif /* PACKETS_H_ */
