/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { 
  Home as HomeIcon, 
  Tv, 
  RefreshCw, 
  Sparkles, 
  Settings, 
  Signal, 
  Volume1, 
  Volume2, 
  MoreHorizontal, 
  Users,
  Play,
  CheckCircle2,
  Zap,
  Share2,
  PlusSquare,
  MessageSquare,
  Heart
} from 'lucide-react';

// --- Constants ---
const TABS = [
  { id: 'home', label: 'Home', icon: HomeIcon },
  { id: 'host', label: 'Host', icon: Tv },
  { id: 'join', label: 'Join', icon: RefreshCw },
  { id: 'disco', label: 'Disco', icon: Sparkles },
];

const AVATAR_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuA9V2_HNmJI98VuS3qmuW51cQFSo6dih3issbM-SgXW08uD-6nluzvpFCh0c57XZ-zmrIcOL08IX_u3UTwPrfPs2gIftVqRbDsiCRAXvv3cykAvmxACR-AdocWsWf2D6nmCAo1iNHT1jvGWviNvN8pOVIqxcBFmEDkDRrzvo67WBgkdNXKlAoaJbx-0eNx3H8UvfNC9Cdx6n8Swc1e-pxcN6_t6MJMGnbNRWuut_u_3ZPrKGqFb_6TzmiAZVd_XD96jZCkLwxUDYuA";
const THEATER_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuBmf2jZGO0fmqanmDgTyAHnWPKCZGQQuJb3DPu8DQZ72XPm4XmUUafAQCs993C6stqnWQ07rAbaDPWfTQTimmDAxPBxk59rKSfe_3sdospbb4MeKXqYXPCYODNnRtRXO_H6JrrH42ngzBQ9p_2WRw7jrk7CyffeBWq3ADwrLER8MsCGWzz2enEI-XnDIXpcy7GpgCnTpR3NJPTf7tDhlSeOb5B_S9vXUXKson4O95Qa6F1eesqCYMMHfz4Gi9XnyddTpdMuWxk0LaA";
const JOIN_TECH_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuAGm7Sm_hueRAW85XWkI3vhmpNEpzxWw1LnyibTzVSmBbZpyv3KGlx0Kv0Iga8Wo9n2p9hB5KhKMYtKzTX03SPINQlti1VOziwU6E8-d0B4a60H-KdFYCsWVymvO8MQn0f2zhd4VuM5aje2yuzAQd0U7JYTBaAdO5sAXxgm2bmxlvTWQYy9w2X4b9-KiVKBYwy9Ek1J79XtDw3wu5imGAjidrN7ZioUJBGMbAPKeZndq-5q4qoVvlN-l6IbCOe0tRy-JVrCHTBRrvQ";
const DISCO_PARTY_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuAwlLMNUmiJrZKGAgeVLScNtQLaafkfTLqLXMx2BskpeG8enwORQYpgPG_lBkqdMX0P_bwJJ6SDVYgmsROza6PfMI_Bu4WheEx0p-7bsr1-rXYVN5WLWw2dQALtSA5f7_jh8_cYVirDViIk44CEw6-TJWSI6v-K0l5DA8Ci4aL2TEGtPO6u_BdQRVWNDJudnWpNSMpMYyYHQdKEY1MvBvRXeWd2W4D1rw4pWfD_iMazrOAZCPJr9Nv71qsMYOSIOZmv44j_wJgo-ic";
const DISCO_LIVE_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuBefaUGr2lmNjow9RcjAmXGu8s8WqZxtsUITLH6sOIL0fXTQx7Dqz0wUnngilGUwRpzZNGk_sLtb2V4q65cfR3H2OZaqqZdVwuHTLe0D9aS-GWlU-bK95s6MS8wClC1IEMYvx0o_gTvil7ykV2TQt8LXZd25UrArqdfIKid8SLaTpROqrz9AJlHkR8I3f_MfxFfXTDgIqQpHg0oWtBvUSv4OEzKxeAfJoiDGDhHIu0LszTGercblaSzVQQUqY-rwvX1uqyhNywCbSo";

// --- Components ---

function Waveform({ count = 30, color = 'bg-secondary' }: { count?: number, color?: string }) {
  return (
    <div className="h-64 flex items-end justify-center gap-1 overflow-hidden px-4 w-full">
      {Array.from({ length: count }).map((_, i) => (
        <motion.div
          key={i}
          className={`waveform-bar flex-1 ${color}`}
          initial={{ height: '20%' }}
          animate={{ 
            height: [`${Math.random() * 40 + 20}%`, `${Math.random() * 60 + 40}%`, `${Math.random() * 40 + 20}%`] 
          }}
          transition={{
            duration: 1 + Math.random(),
            repeat: Infinity,
            ease: "easeInOut",
            delay: i * 0.05
          }}
        />
      ))}
    </div>
  );
}

function Header() {
  return (
    <header className="fixed top-0 w-full z-50 bg-background/80 backdrop-blur-xl border-b border-primary/15">
      <div className="flex justify-between items-center px-6 py-4">
        <div className="flex items-center gap-3">
          <motion.div 
            whileHover={{ scale: 1.05 }}
            className="w-10 h-10 rounded-full overflow-hidden border border-secondary/30 cursor-pointer"
          >
            <img 
              referrerPolicy="no-referrer"
              src={AVATAR_URL} 
              alt="User" 
              className="w-full h-full object-cover" 
            />
          </motion.div>
        </div>
        <motion.h1 
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="text-2xl font-black tracking-tighter text-primary drop-shadow-[0_0_10px_rgba(237,204,88,0.3)] uppercase"
        >
          SyncWave
        </motion.h1>
        <motion.button 
          whileHover={{ rotate: 90, color: '#edcc58' }}
          className="text-on-surface-variant hover:text-primary transition-colors"
        >
          <Settings size={22} />
        </motion.button>
      </div>
    </header>
  );
}

function Nav({ activeTab, setActiveTab }: { activeTab: string, setActiveTab: (id: string) => void }) {
  return (
    <nav className="fixed bottom-0 left-0 w-full z-50 bg-surface-container-lowest/90 backdrop-blur-2xl rounded-t-[2rem] shadow-[0_-10px_40px_rgba(0,0,0,0.5)]">
      <div className="flex justify-around items-center px-4 pb-8 pt-4">
        {TABS.map((tab) => {
          const isActive = activeTab === tab.id;
          const Icon = tab.icon;
          return (
            <motion.button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              whileHover={{ scale: 1.05 }}
              whileTap={{ scale: 0.95 }}
              className={`flex flex-col items-center justify-center px-5 py-2 transition-all duration-300 relative ${
                isActive ? 'text-surface bg-gradient-to-br from-primary to-primary-container rounded-full px-8 scale-110 border border-primary/35 shadow-[0_8px_24px_rgba(237,204,88,0.35)]' : 'text-on-surface-variant hover:text-on-surface'
              }`}
            >
              <Icon size={isActive ? 20 : 22} strokeWidth={isActive ? 3 : 2} />
              <span className="text-[10px] font-bold tracking-wider uppercase mt-1">
                {tab.label}
              </span>
              {isActive && (
                <motion.div 
                  layoutId="activeTabGlow"
                  className="absolute inset-0 bg-primary/20 blur-xl rounded-full -z-10"
                />
              )}
            </motion.button>
          );
        })}
      </div>
    </nav>
  );
}

function HomeScreen() {
  return (
    <motion.div 
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, scale: 1.05 }}
      transition={{ duration: 0.5, ease: "circOut" }}
      className="space-y-12"
    >
      <section className="text-center space-y-4">
        <motion.label 
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          className="inline-block px-4 py-1.5 rounded-full bg-surface-container-high border border-outline-variant/20 text-on-surface-variant text-[10px] tracking-[0.2em] uppercase font-bold"
        >
          Now Streaming
        </motion.label>
        <motion.h2 
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
          className="text-5xl md:text-7xl font-bold tracking-tight text-on-surface leading-tight"
        >
          Watch together.<br/>
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-primary to-primary-container">
            Hear privately.
          </span>
        </motion.h2>
      </section>

      <section className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {/* Host Card */}
        <motion.div 
          whileHover={{ y: -5 }}
          className="group relative overflow-hidden rounded-lg bg-surface-container-low aspect-[4/5] flex flex-col justify-end p-8 border border-outline-variant/10 hover:border-primary/30 transition-all duration-500 cursor-pointer"
        >
          <div className="absolute inset-0 z-0 opacity-40 group-hover:opacity-60 transition-opacity duration-700">
            <motion.img 
              whileHover={{ scale: 1.1 }}
              transition={{ duration: 1.5 }}
              referrerPolicy="no-referrer" 
              src={THEATER_URL} 
              alt="Theater" 
              className="w-full h-full object-cover" 
            />
            <div className="absolute inset-0 bg-gradient-to-t from-background via-background/40 to-transparent" />
          </div>
          <div className="relative z-10 space-y-4">
            <motion.div 
              whileHover={{ scale: 1.1, rotate: 5 }}
              className="w-14 h-14 rounded-full bg-primary flex items-center justify-center text-on-primary shadow-[0_0_20px_rgba(237,204,88,0.3)]"
            >
              <Tv size={28} />
            </motion.div>
            <div>
              <h3 className="text-3xl font-bold text-primary">Host</h3>
              <p className="text-on-surface-variant text-sm mt-2 leading-relaxed">Start a private screening. You control the playhead, they feel the bass.</p>
            </div>
            <motion.button 
              whileHover={{ scale: 1.02, backgroundColor: '#edcc58' }}
              whileTap={{ scale: 0.98 }}
              className="w-full py-4 rounded-full bg-primary text-on-primary font-bold tracking-wide uppercase text-xs border border-primary/35 shadow-[0_10px_26px_rgba(237,204,88,0.22)] hover:shadow-[0_14px_34px_rgba(237,204,88,0.3)] hover:-translate-y-0.5 transition-all duration-300"
            >
              Create Room
            </motion.button>
          </div>
        </motion.div>

        {/* Join Card */}
        <motion.div 
          whileHover={{ y: -5 }}
          className="group relative overflow-hidden rounded-lg bg-surface-container-low aspect-[4/5] flex flex-col justify-end p-8 border border-outline-variant/10 hover:border-secondary/30 transition-all duration-500 cursor-pointer"
        >
          <div className="absolute inset-0 z-0 opacity-40 group-hover:opacity-60 transition-opacity duration-700">
            <motion.img 
              whileHover={{ scale: 1.1 }}
              transition={{ duration: 1.5 }}
              referrerPolicy="no-referrer" 
              src={JOIN_TECH_URL} 
              alt="Join" 
              className="w-full h-full object-cover" 
            />
            <div className="absolute inset-0 bg-gradient-to-t from-background via-background/40 to-transparent" />
          </div>
          <div className="relative z-10 space-y-4">
            <motion.div 
              whileHover={{ scale: 1.1, rotate: -5 }}
              className="w-14 h-14 rounded-full bg-secondary flex items-center justify-center text-on-secondary shadow-[0_0_20px_rgba(69,232,215,0.3)]"
            >
              <RefreshCw size={28} />
            </motion.div>
            <div>
              <h3 className="text-3xl font-bold text-secondary">Join</h3>
              <p className="text-on-surface-variant text-sm mt-2 leading-relaxed">Enter a friend's room code and sync your audio in perfect harmony.</p>
            </div>
            <motion.button 
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              className="w-full py-4 rounded-full bg-secondary text-on-secondary font-bold tracking-wide uppercase text-xs border border-secondary/35 shadow-[0_10px_26px_rgba(69,232,215,0.18)] hover:shadow-[0_14px_34px_rgba(69,232,215,0.28)] hover:-translate-y-0.5 transition-all duration-300"
            >
              Enter Code
            </motion.button>
          </div>
        </motion.div>

        {/* Disco Card */}
        <motion.div 
          whileHover={{ y: -5 }}
          className="group relative overflow-hidden rounded-lg bg-surface-container-low aspect-[4/5] flex flex-col justify-end p-8 border border-outline-variant/10 hover:border-tertiary/30 transition-all duration-500 md:col-span-2 lg:col-span-1 cursor-pointer"
        >
          <div className="absolute inset-0 z-0 opacity-40 group-hover:opacity-60 transition-opacity duration-700">
            <motion.img 
              whileHover={{ scale: 1.1 }}
              transition={{ duration: 1.5 }}
              referrerPolicy="no-referrer" 
              src={DISCO_PARTY_URL} 
              alt="Disco" 
              className="w-full h-full object-cover" 
            />
            <div className="absolute inset-0 bg-gradient-to-t from-background/70 via-background/20 to-transparent" />
          </div>
          <div className="relative z-10 space-y-4">
            <motion.div 
              whileHover={{ scale: 1.1, rotate: 5 }}
              className="w-14 h-14 rounded-full bg-tertiary flex items-center justify-center text-on-tertiary shadow-[0_0_20px_rgba(215,197,255,0.3)]"
            >
              <Sparkles size={28} />
            </motion.div>
            <div>
              <h3 className="text-3xl font-bold text-tertiary">Disco</h3>
              <p className="text-on-surface-variant text-sm mt-2 leading-relaxed">Broadcast music to anyone nearby. Transform any space into a club.</p>
            </div>
            <motion.button 
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              className="w-full py-4 rounded-full bg-tertiary text-on-tertiary font-bold tracking-wide uppercase text-xs border border-tertiary/35 shadow-[0_10px_26px_rgba(215,197,255,0.2)] hover:shadow-[0_14px_34px_rgba(215,197,255,0.3)] hover:-translate-y-0.5 transition-all duration-300"
            >
              Go Live
            </motion.button>
          </div>
        </motion.div>
      </section>

      <section className="max-w-md mx-auto text-center pt-8 pb-12">
        <p className="text-on-surface-variant text-base leading-relaxed opacity-80">
          Everyone hears the same thing. <br/>
          <span className="font-semibold text-on-surface">On their own earbuds.</span>
        </p>
      </section>
    </motion.div>
  );
}

function HostScreen() {
  return (
    <motion.div 
      initial={{ opacity: 0, x: 20 }}
      animate={{ opacity: 1, x: 0 }}
      exit={{ opacity: 0, x: -20 }}
      transition={{ duration: 0.4, ease: "easeOut" }}
      className="space-y-8 pb-12"
    >
      <section className="relative bg-surface-container-lowest rounded-lg p-8 border border-outline-variant/10 shadow-2xl overflow-hidden">
        <div className="absolute inset-0 bg-gradient-to-br from-primary/5 to-transparent pointer-events-none" />
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-8 relative z-10">
          <div className="space-y-2">
            <span className="text-primary font-bold text-xs uppercase tracking-[0.3em]">Now Streaming</span>
            <h1 className="text-5xl md:text-7xl font-black tracking-tighter text-on-surface">SESSION COMMAND</h1>
            <div className="flex items-center gap-4 mt-4">
              <motion.div 
                whileHover={{ scale: 1.05 }}
                className="px-4 py-2 bg-primary/10 border border-primary/20 rounded-full flex items-center gap-2 cursor-pointer transition-colors hover:bg-primary/20"
              >
                <span className="w-2 h-2 bg-primary rounded-full animate-pulse shadow-[0_0_8px_#edcc58]" />
                <span className="text-primary font-bold tracking-widest uppercase text-sm">SW-4829</span>
              </motion.div>
              <div className="flex flex-col">
                <span className="text-[10px] text-on-surface-variant uppercase tracking-widest">Host IP</span>
                <span className="text-sm font-mono text-on-surface">192.168.1.104</span>
              </div>
            </div>
          </div>
          
          <div className="w-full md:w-auto flex flex-col gap-1 items-end">
            <Waveform count={16} color="bg-primary" />
            <span className="text-[10px] text-primary/60 font-bold uppercase tracking-widest mt-2">Live Waveform Feedback</span>
          </div>
        </div>
      </section>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {[
          { label: 'Device Name', value: 'PRO-COMMAND-X1', icon: CheckCircle2, status: 'System Optimal', color: 'text-secondary' },
          { label: 'Total Listeners', value: '12 Active', icon: Users, status: 'Peak Capacity', color: 'text-primary' },
          { label: 'Global Latency', value: '14ms', icon: Zap, status: 'Ultra Low Sync', color: 'text-secondary' }
        ].map((stat, i) => {
          const Icon = stat.icon;
          return (
            <motion.div 
              key={i}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: i * 0.1 }}
              whileHover={{ scale: 1.02 }}
              className="bg-surface-container-low p-6 rounded-lg border border-outline-variant/10 cursor-default"
            >
              <span className="text-xs text-on-surface-variant uppercase tracking-widest font-bold">{stat.label}</span>
              <p className="text-2xl font-bold text-on-surface mt-2">{stat.value}</p>
              <div className={`mt-4 flex items-center gap-2 ${stat.color} font-medium`}>
                <Icon size={14} />
                <span className="text-xs uppercase tracking-tighter">{stat.status}</span>
              </div>
            </motion.div>
          );
        })}
      </div>

      <section className="space-y-6">
        <div className="flex justify-between items-end">
          <div>
            <h2 className="text-2xl font-black text-primary uppercase tracking-tighter">Listener Roster</h2>
            <p className="text-on-surface-variant text-sm">Real-time connection status monitoring</p>
          </div>
          <motion.button 
            whileHover={{ scale: 1.05 }}
            whileTap={{ scale: 0.95 }}
            className="bg-primary hover:bg-primary-container text-on-primary px-6 py-2 rounded-full font-bold text-xs uppercase tracking-widest border border-primary/35 shadow-[0_10px_24px_rgba(237,204,88,0.22)] hover:shadow-[0_14px_30px_rgba(237,204,88,0.3)] hover:-translate-y-0.5 transition-all duration-300"
          >
            Sync All Nodes
          </motion.button>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {[
            { name: 'Alex_Sync', device: 'iPhone 15 Pro', ms: '12ms', color: 'bg-secondary/10 text-secondary' },
            { name: 'Sarah_K', device: 'Web Client', ms: '18ms', color: 'bg-secondary/10 text-secondary' },
            { name: 'Jordan88', device: 'Android 14', ms: '34ms', color: 'bg-tertiary/10 text-tertiary' },
            { name: 'Guest_42', device: 'Smart TV', ms: '142ms', color: 'bg-error/10 text-error' },
          ].map((l, i) => (
            <motion.div 
              key={i} 
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: i * 0.05 }}
              whileHover={{ x: 5, backgroundColor: 'rgba(255,255,255,0.05)' }}
              className="bg-surface-container-high/50 p-4 rounded-lg flex items-center justify-between border border-outline-variant/5 transition-colors"
            >
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-surface-container-lowest flex items-center justify-center border border-primary/20">
                  <Users size={18} className="text-primary" />
                </div>
                <div>
                  <p className="text-on-surface font-bold text-sm">{l.name}</p>
                  <p className="text-[10px] text-on-surface-variant uppercase">{l.device}</p>
                </div>
              </div>
              <div className={`px-2 py-1 rounded text-[10px] font-black uppercase tracking-tighter ${l.color}`}>
                {l.ms}
              </div>
            </motion.div>
          ))}
        </div>
      </section>
    </motion.div>
  );
}

function JoinScreen() {
  return (
    <motion.div 
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -20 }}
      className="flex flex-col items-center justify-center space-y-12"
    >
      <div className="text-center relative z-10">
        <motion.div 
          animate={{ scale: [1, 1.05, 1] }}
          transition={{ duration: 2, repeat: Infinity }}
          className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-secondary-container/20 border border-secondary/20 mb-4"
        >
          <div className="w-2 h-2 rounded-full bg-secondary animate-pulse shadow-[0_0_8px_#45e8d7]" />
          <span className="text-secondary text-[10px] font-bold tracking-widest uppercase">Live Session</span>
        </motion.div>
        <h2 className="text-5xl md:text-7xl font-extrabold tracking-tighter shadow-on-surface mb-2">Midnight Echoes</h2>
        <p className="text-on-surface-variant font-medium tracking-wide">Hosted by <span className="text-secondary">Alex Rivera</span></p>
      </div>

      <motion.div 
        initial={{ scale: 0.9, opacity: 0 }}
        animate={{ scale: 1, opacity: 1 }}
        transition={{ delay: 0.2 }}
        className="w-full max-w-4xl glass-panel p-8 rounded-lg border border-outline-variant/10 shadow-2xl relative"
      >
        <Waveform count={40} color="bg-secondary" />

        <div className="mt-12 flex flex-col md:flex-row justify-between items-center gap-8 md:gap-4 border-t border-outline-variant/10 pt-8">
          <motion.div 
            whileHover={{ backgroundColor: 'rgba(255,255,255,0.05)' }}
            className="flex items-center gap-4 bg-surface-container-high/50 px-6 py-3 rounded-full border border-outline-variant/10 cursor-pointer transition-colors"
          >
            <Signal size={20} className="text-secondary" />
            <div>
              <p className="text-[10px] uppercase tracking-widest text-on-surface-variant font-bold">Connection</p>
              <p className="text-sm font-bold text-on-surface">Excellent (24ms)</p>
            </div>
          </motion.div>
          
          <div className="flex items-center gap-6 w-full md:w-1/2">
            <Volume1 className="text-on-surface-variant" size={20} />
            <div className="relative w-full h-2 bg-surface-container-lowest rounded-full overflow-hidden">
              <motion.div 
                animate={{ width: ['65%', '70%', '65%'] }}
                transition={{ duration: 3, repeat: Infinity, ease: "easeInOut" }}
                className="absolute top-0 left-0 h-full bg-gradient-to-r from-secondary to-secondary-container" 
              />
            </div>
            <Volume2 className="text-on-surface-variant" size={20} />
          </div>
        </div>
      </motion.div>

      <div className="flex items-center gap-4">
        <div className="flex -space-x-3">
          {[1,2,3].map(i => (
            <motion.div 
              key={i} 
              whileHover={{ y: -5, zIndex: 50 }}
              className="w-10 h-10 rounded-full border-2 border-surface bg-gray-800 cursor-pointer" 
            />
          ))}
          <div className="w-10 h-10 rounded-full border-2 border-surface bg-surface-container-high flex items-center justify-center text-[10px] font-bold text-secondary">+12</div>
        </div>
        <p className="text-sm text-on-surface-variant font-medium">Listening now</p>
      </div>
    </motion.div>
  );
}

function DiscoScreen() {
  return (
    <motion.div 
      initial={{ opacity: 0, filter: 'blur(10px)' }}
      animate={{ opacity: 1, filter: 'blur(0px)' }}
      exit={{ opacity: 0, filter: 'blur(10px)' }}
      className="space-y-8 pb-12"
    >
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-3">
          <div className="relative flex h-3 w-3">
            <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-tertiary opacity-75"></span>
            <span className="relative inline-flex rounded-full h-3 w-3 bg-tertiary"></span>
          </div>
          <span className="font-bold uppercase text-tertiary tracking-tight">Disco Mode Live</span>
        </div>
        <motion.div 
          whileHover={{ scale: 1.05 }}
          className="bg-surface-container-high px-4 py-2 rounded-full flex items-center gap-2 border border-tertiary/10 cursor-pointer"
        >
          <Users size={16} className="text-tertiary" />
          <span className="font-bold text-tertiary">2,481</span>
          <span className="text-[10px] text-on-surface-variant uppercase tracking-widest font-medium">Listeners</span>
        </motion.div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-12 gap-6">
        <div className="md:col-span-8 flex flex-col gap-6">
          <motion.div 
            whileHover={{ scale: 1.01 }}
            className="relative aspect-video rounded-lg overflow-hidden shadow-2xl group cursor-pointer"
          >
            <img referrerPolicy="no-referrer" src={DISCO_LIVE_URL} alt="Disco" className="w-full h-full object-cover transition-transform duration-1000 group-hover:scale-105" />
            <div className="absolute inset-0 bg-gradient-to-t from-background/65 via-transparent to-transparent" />
            <div className="absolute bottom-6 left-6 right-6 flex items-end gap-1 h-12">
              {Array.from({ length: 20 }).map((_, i) => (
                <motion.div 
                  key={i} 
                  className="flex-1 bg-tertiary/80 rounded-t-sm" 
                  animate={{ height: [`${Math.random() * 40 + 40}%`, `${Math.random() * 40 + 60}%`, `${Math.random() * 40 + 40}%`] }}
                  transition={{ duration: 0.8 + Math.random(), repeat: Infinity, delay: i * 0.03 }}
                />
              ))}
            </div>
            <div className="absolute top-6 left-6">
              <motion.div 
                initial={{ x: -20, opacity: 0 }}
                animate={{ x: 0, opacity: 1 }}
                className="bg-black/40 backdrop-blur-md px-4 py-2 rounded-lg"
              >
                <p className="text-[10px] text-tertiary uppercase tracking-[0.2em] font-bold mb-1">Now Streaming</p>
                <h2 className="text-2xl font-extrabold tracking-tight text-white font-headline">Neon Midnight (Disco Edit)</h2>
                <p className="text-sm text-on-surface-variant">ft. Solara Wave • 128 BPM</p>
              </motion.div>
            </div>
            {/* Play Button Overlay on Hover */}
            <div className="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity bg-background/20 backdrop-blur-sm">
               <motion.div 
                whileHover={{ scale: 1.2 }}
                className="w-16 h-16 rounded-full bg-tertiary flex items-center justify-center text-on-tertiary"
               >
                 <Play fill="currentColor" />
               </motion.div>
            </div>
          </motion.div>

          <div className="flex items-center gap-4">
            <motion.button 
              whileHover={{ scale: 1.02, textShadow: "0 0 8px rgba(255,255,255,0.5)" }}
              whileTap={{ scale: 0.98 }}
              className="flex-1 disco-gradient text-on-tertiary font-bold py-4 rounded-lg flex items-center justify-center gap-2 border border-tertiary/30 shadow-[0_10px_26px_rgba(215,197,255,0.2)] hover:shadow-[0_14px_34px_rgba(215,197,255,0.28)] hover:-translate-y-0.5 transition-all duration-300"
            >
              <Heart size={20} fill="currentColor" />
              Vibe Check
            </motion.button>
            <motion.button 
              whileHover={{ scale: 1.1, backgroundColor: 'rgba(215, 197, 255, 0.2)' }}
              whileTap={{ scale: 0.9 }}
              className="w-16 h-16 bg-surface-container-high rounded-lg flex items-center justify-center text-tertiary border border-tertiary/20 shadow-[0_8px_20px_rgba(0,0,0,0.25)] hover:shadow-[0_12px_28px_rgba(215,197,255,0.22)] transition-all duration-300"
            >
              <Share2 size={24} />
            </motion.button>
            <motion.button 
              whileHover={{ scale: 1.1, backgroundColor: 'rgba(215, 197, 255, 0.2)' }}
              whileTap={{ scale: 0.9 }}
              className="w-16 h-16 bg-surface-container-high rounded-lg flex items-center justify-center text-tertiary border border-tertiary/20 shadow-[0_8px_20px_rgba(0,0,0,0.25)] hover:shadow-[0_12px_28px_rgba(215,197,255,0.22)] transition-all duration-300"
            >
              <PlusSquare size={24} />
            </motion.button>
          </div>
        </div>

        <div className="md:col-span-4 flex flex-col gap-6">
          <div className="bg-surface-container-high p-6 rounded-lg border border-tertiary/5 h-full min-h-[300px]">
            <h3 className="text-sm font-bold uppercase tracking-widest text-tertiary mb-4">Live Social Feed</h3>
            <div className="space-y-4">
              {[
                { name: 'Alex M.', msg: 'This transition is actually insane! ⚡️' },
                { name: 'Jordan D.', msg: 'Joined the vibe. London checking in!' },
                { name: 'Marco Polo', msg: 'Disco mode hits different tonight.' }
              ].map((m, i) => (
                <motion.div 
                  key={i} 
                  initial={{ opacity: 0, x: 10 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: 0.3 + i * 0.1 }}
                  className="flex gap-3 items-start group cursor-pointer"
                >
                  <div className="w-8 h-8 rounded-full bg-gray-700 transition-transform group-hover:scale-110" />
                  <div className="flex-1">
                    <p className="text-xs font-bold text-on-surface group-hover:text-tertiary transition-colors">{m.name}</p>
                    <p className="text-xs text-on-surface-variant leading-relaxed">{m.msg}</p>
                  </div>
                </motion.div>
              ))}
              <motion.div 
                initial={{ scale: 0.95 }}
                animate={{ scale: [1, 1.02, 1] }}
                transition={{ duration: 4, repeat: Infinity }}
                className="bg-tertiary/10 border border-tertiary/20 p-3 rounded-lg mt-4"
              >
                <p className="text-[10px] text-tertiary font-bold uppercase tracking-tighter">New Syncer</p>
                <p className="text-xs text-on-surface italic">Sara just synced with your stream.</p>
              </motion.div>
            </div>
          </div>
        </div>
      </div>
    </motion.div>
  );
}

// --- Main App ---

export default function App() {
  const [activeTab, setActiveTab] = useState('home');

  return (
    <div className="min-h-screen bg-background text-on-surface font-sans selection:bg-primary selection:text-on-primary overflow-x-hidden">
      <Header />
      
      <main className="pt-24 pb-32 px-6 max-w-7xl mx-auto min-h-screen">
        <AnimatePresence mode="wait">
          {activeTab === 'home' && <HomeScreen key="home" />}
          {activeTab === 'host' && <HostScreen key="host" />}
          {activeTab === 'join' && <JoinScreen key="join" />}
          {activeTab === 'disco' && <DiscoScreen key="disco" />}
        </AnimatePresence>
      </main>

      <Nav activeTab={activeTab} setActiveTab={setActiveTab} />
      
      {/* Dynamic Ambient Background */}
      <motion.div 
        animate={{ 
          scale: [1, 1.2, 1],
          opacity: [0.05, 0.08, 0.05],
          rotate: [0, 90, 180, 270, 360]
        }}
        transition={{ duration: 20, repeat: Infinity, ease: "linear" }}
        className="fixed top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-primary/20 rounded-full blur-[150px] pointer-events-none -z-10" 
      />
      
      {/* Grain Overlay */}
      <div className="fixed inset-0 pointer-events-none opacity-[0.03] z-[100] bg-[url('https://grainy-gradients.vercel.app/noise.svg')]" />
    </div>
  );
}
